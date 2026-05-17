package com.ruoximall.module.cart.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.cart.dto.CartVO;
import com.ruoximall.module.cart.entity.CartItem;
import com.ruoximall.module.cart.mapper.CartMapper;
import com.ruoximall.module.cart.converter.CartConverter;
import com.ruoximall.module.cart.service.CartService;
import com.ruoximall.module.product.entity.Product;
import com.ruoximall.module.product.entity.ProductSku;
import com.ruoximall.module.product.mapper.ProductMapper;
import com.ruoximall.module.product.mapper.ProductSkuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId, Long productId, Long skuId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() == 0) {
            throw new BusinessException(404, "商品不存在");
        }

        // 检查该商品是否有 SKU，有则必须选规格
        List<ProductSku> allSkus = productSkuMapper.selectList(
                new LambdaQueryWrapper<ProductSku>().eq(ProductSku::getProductId, productId));
        boolean hasSkus = !allSkus.isEmpty();

        if (hasSkus && skuId == null) {
            throw new BusinessException(400, "请选择商品规格");
        }

        if (skuId != null) {
            ProductSku sku = productSkuMapper.selectById(skuId);
            if (sku == null || !sku.getProductId().equals(productId)) {
                throw new BusinessException(404, "SKU不存在");
            }
            if (sku.getStatus() != null && sku.getStatus() == 0) {
                throw new BusinessException(400, "该规格已下架");
            }
            if (sku.getStock() < quantity) {
                throw new BusinessException(400, "SKU库存不足");
            }
        } else {
            if (product.getStock() < quantity) {
                throw new BusinessException(400, "库存不足");
            }
        }

        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId)
                .eq(skuId != null, CartItem::getSkuId, skuId);
        CartItem existing = cartMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartMapper.updateById(existing);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setSkuId(skuId);
            item.setQuantity(quantity);
            item.setSelected(1);
            cartMapper.insert(item);
        }

        // 加购即扣减库存
        deductStock(productId, skuId, quantity);
    }

    @Override
    public List<CartVO> list(Long userId) {
        List<CartItem> items = cartMapper.selectList(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));

        return items.stream().map(item -> {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) return null;

            CartVO vo = CartConverter.INSTANCE.toVO(item, product);

            if (item.getSkuId() != null) {
                ProductSku sku = productSkuMapper.selectById(item.getSkuId());
                if (sku != null) {
                    vo.setPrice(sku.getPrice());
                    vo.setStock(sku.getStatus() != null && sku.getStatus() == 0 ? 0 : sku.getStock());
                    vo.setSkuName(sku.getName() + (sku.getStatus() != null && sku.getStatus() == 0 ? " [已下架]" : ""));
                }
            } else {
                vo.setPrice(product.getPrice());
                vo.setStock(product.getStock());
            }

            return vo;
        }).filter(v -> v != null).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(Long userId, Long cartId, Integer quantity) {
        CartItem item = cartMapper.selectById(cartId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException(404, "购物车记录不存在");
        }

        int oldQty = item.getQuantity();
        int diff = quantity - oldQty;

        if (diff > 0) {
            // 增加数量 → 再扣 diff 库存
            if (item.getSkuId() != null) {
                ProductSku sku = productSkuMapper.selectById(item.getSkuId());
                if (sku != null && sku.getStock() < diff) {
                    throw new BusinessException(400, "SKU库存不足");
                }
            } else {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null && product.getStock() < diff) {
                    throw new BusinessException(400, "库存不足");
                }
            }
        }

        item.setQuantity(quantity);
        cartMapper.updateById(item);

        // 调整库存（正数扣减，负数释放）
        deductStock(item.getProductId(), item.getSkuId(), diff);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleSelect(Long userId, Long cartId) {
        CartItem item = cartMapper.selectById(cartId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException(404, "购物车记录不存在");
        }
        item.setSelected(item.getSelected() == 1 ? 0 : 1);
        cartMapper.updateById(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, Long cartId) {
        CartItem item = cartMapper.selectById(cartId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException(404, "购物车记录不存在");
        }
        cartMapper.deleteById(cartId);

        // 释放库存
        deductStock(item.getProductId(), item.getSkuId(), -item.getQuantity());
    }

    private void deductStock(Long productId, Long skuId, int delta) {
        if (delta == 0) return;
        if (skuId != null) {
            productSkuMapper.deductStock(skuId, delta);
            // 同步更新 product 级别库存，保持 t_product.stock 与 SKU 库存合计一致
            productMapper.deductStock(productId, delta);
        } else {
            productMapper.deductStock(productId, delta);
        }
    }
}
