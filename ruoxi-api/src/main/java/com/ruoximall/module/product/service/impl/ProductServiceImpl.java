package com.ruoximall.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoximall.common.PageResult;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.product.dto.CreateProductRequest;
import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.entity.Category;
import com.ruoximall.module.product.entity.Product;
import com.ruoximall.module.product.mapper.CategoryMapper;
import com.ruoximall.module.product.mapper.ProductMapper;
import com.ruoximall.module.product.converter.ProductConverter;
import com.ruoximall.module.product.entity.ProductImage;
import com.ruoximall.module.product.entity.ProductSku;
import com.ruoximall.module.product.mapper.ProductImageMapper;
import com.ruoximall.module.product.mapper.ProductSkuMapper;
import com.ruoximall.module.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final ProductImageMapper productImageMapper;
    private final ProductSkuMapper productSkuMapper;

    @Override
    public PageResult<ProductVO> adminList(Integer page, Integer size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            java.util.List<Long> catIds = new java.util.ArrayList<>();
            catIds.add(categoryId);
            collectChildIds(categoryId, catIds);
            wrapper.in(Product::getCategoryId, catIds);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }
        wrapper.orderByDesc(Product::getCreatedAt);

        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, String> categoryMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        var records = pageResult.getRecords().stream()
                .map(p -> {
                    ProductVO vo = toVO(p, categoryMap.getOrDefault(p.getCategoryId(), ""));
                    List<ProductSku> skus = productSkuMapper.selectList(
                            new LambdaQueryWrapper<ProductSku>()
                                    .eq(ProductSku::getProductId, p.getId()));
                    vo.setSkus(skus.stream().map(sku -> ProductVO.SkuVO.builder()
                            .id(sku.getId())
                            .name(sku.getName())
                            .price(sku.getPrice())
                            .stock(sku.getStock())
                            .skuCode(sku.getSkuCode())
                            .status(sku.getStatus())
                            .build()).toList());
                    if (!skus.isEmpty()) {
                        vo.setStock(skus.stream().filter(s -> s.getStatus() == 1).mapToInt(ProductSku::getStock).sum());
                    }
                    // 加载图片列表
                    List<ProductImage> images = productImageMapper.selectList(
                            new LambdaQueryWrapper<ProductImage>()
                                    .eq(ProductImage::getProductId, p.getId())
                                    .orderByAsc(ProductImage::getSortOrder));
                    vo.setImages(images.stream().map(img -> ProductVO.ImageVO.builder()
                            .id(img.getId())
                            .imageUrl(img.getImageUrl())
                            .isMain(img.getIsMain())
                            .sortOrder(img.getSortOrder())
                            .build()).toList());
                    return vo;
                })
                .toList();

        return new PageResult<>(records, pageResult.getTotal(), page, size);
    }

    @Override
    public PageResult<ProductVO> list(Integer page, Integer size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1);
        if (categoryId != null) {
            java.util.List<Long> catIds = new java.util.ArrayList<>();
            catIds.add(categoryId);
            collectChildIds(categoryId, catIds);
            wrapper.in(Product::getCategoryId, catIds);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }
        wrapper.orderByDesc(Product::getCreatedAt);

        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);

        Map<Long, String> categoryMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        var records = pageResult.getRecords().stream()
                .map(p -> {
                    ProductVO vo = toVO(p, categoryMap.getOrDefault(p.getCategoryId(), ""));
                    List<ProductSku> skus = productSkuMapper.selectList(
                            new LambdaQueryWrapper<ProductSku>()
                                    .eq(ProductSku::getProductId, p.getId())
                                    .eq(ProductSku::getStatus, 1));
                    if (!skus.isEmpty()) {
                        vo.setStock(skus.stream().mapToInt(ProductSku::getStock).sum());
                        vo.setPrice(skus.stream().map(ProductSku::getPrice).min(java.math.BigDecimal::compareTo).orElse(p.getPrice()));
                    }
                    return vo;
                })
                .toList();

        return new PageResult<>(records, pageResult.getTotal(), page, size);
    }

    @Override
    public ProductVO detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() == 0) {
            throw new BusinessException(404, "商品不存在");
        }

        Category category = categoryMapper.selectById(product.getCategoryId());
        String categoryName = category != null ? category.getName() : "";

        ProductVO vo = toVO(product, categoryName);

        // 加载主图列表
        List<ProductImage> images = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, id)
                        .orderByAsc(ProductImage::getSortOrder));
        vo.setImages(images.stream().map(img -> ProductVO.ImageVO.builder()
                .id(img.getId())
                .imageUrl(img.getImageUrl())
                .isMain(img.getIsMain())
                .sortOrder(img.getSortOrder())
                .build()).toList());

        List<ProductSku> skus = productSkuMapper.selectList(
                new LambdaQueryWrapper<ProductSku>()
                        .eq(ProductSku::getProductId, id));
        vo.setSkus(skus.stream().map(sku -> ProductVO.SkuVO.builder()
                .id(sku.getId())
                .name(sku.getName())
                .price(sku.getPrice())
                .stock(sku.getStock())
                .skuCode(sku.getSkuCode())
                .status(sku.getStatus())
                .build()).toList());
        if (!skus.isEmpty()) {
            vo.setStock(skus.stream().filter(s -> s.getStatus() == 1).mapToInt(ProductSku::getStock).sum());
        }

        return vo;
    }

    private ProductVO toVO(Product p, String categoryName) {
        ProductVO vo = ProductConverter.INSTANCE.toVO(p);
        vo.setCategoryName(categoryName);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO createProduct(CreateProductRequest req) {
        Product product = new Product();
        product.setCategoryId(req.getCategoryId());
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setDetailHtml(req.getDetailHtml());
        product.setPrice(req.getPrice() != null ? req.getPrice() : java.math.BigDecimal.ZERO);
        product.setStock(req.getStock() != null ? req.getStock() : 0);
        product.setImageUrl(req.getImageUrl());
        product.setSpecNames(req.getSpecNames());
        product.setStatus(1);
        productMapper.insert(product);

        // 保存图片
        if (req.getImages() != null) {
            for (var img : req.getImages()) {
                ProductImage pi = new ProductImage();
                pi.setProductId(product.getId());
                pi.setImageUrl(img.getImageUrl());
                pi.setIsMain(img.getIsMain() != null ? img.getIsMain() : 0);
                pi.setSortOrder(img.getSortOrder() != null ? img.getSortOrder() : 0);
                productImageMapper.insert(pi);
            }
        }

        if (req.getSkus() != null && !req.getSkus().isEmpty()) {
            java.math.BigDecimal minPrice = null;
            int skuStock = 0;
            for (var sku : req.getSkus()) {
                ProductSku ps = new ProductSku();
                ps.setProductId(product.getId());
                ps.setName(sku.getName());
                ps.setPrice(sku.getPrice());
                ps.setStock(sku.getStock() != null ? sku.getStock() : 0);
                ps.setSkuCode(sku.getSkuCode());
                ps.setImageUrl(sku.getImageUrl());
                ps.setStatus(1);
                productSkuMapper.insert(ps);
                skuStock += ps.getStock();
                if (minPrice == null || sku.getPrice().compareTo(minPrice) < 0) {
                    minPrice = sku.getPrice();
                }
            }
            product.setPrice(minPrice != null ? minPrice : product.getPrice());
            product.setStock(skuStock);
            productMapper.updateById(product);
        }

        return detail(product.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO updateProduct(Long id, CreateProductRequest req) {
        Product product = productMapper.selectById(id);
        if (product == null) throw new BusinessException(404, "商品不存在");
        product.setCategoryId(req.getCategoryId());
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setDetailHtml(req.getDetailHtml());
        product.setPrice(req.getPrice() != null ? req.getPrice() : java.math.BigDecimal.ZERO);
        product.setStock(req.getStock() != null ? req.getStock() : 0);
        product.setImageUrl(req.getImageUrl());
        product.setSpecNames(req.getSpecNames());
        productMapper.updateById(product);

        // 替换图片
        productImageMapper.delete(new LambdaQueryWrapper<ProductImage>().eq(ProductImage::getProductId, id));
        if (req.getImages() != null) {
            for (var img : req.getImages()) {
                ProductImage pi = new ProductImage();
                pi.setProductId(id);
                pi.setImageUrl(img.getImageUrl());
                pi.setIsMain(img.getIsMain() != null ? img.getIsMain() : 0);
                pi.setSortOrder(img.getSortOrder() != null ? img.getSortOrder() : 0);
                productImageMapper.insert(pi);
            }
        }

        productSkuMapper.delete(new LambdaQueryWrapper<ProductSku>().eq(ProductSku::getProductId, id));
        if (req.getSkus() != null && !req.getSkus().isEmpty()) {
            java.math.BigDecimal minPrice = null;
            int skuStock = 0;
            for (var sku : req.getSkus()) {
                ProductSku ps = new ProductSku();
                ps.setProductId(id);
                ps.setName(sku.getName());
                ps.setPrice(sku.getPrice());
                ps.setStock(sku.getStock() != null ? sku.getStock() : 0);
                ps.setSkuCode(sku.getSkuCode());
                ps.setImageUrl(sku.getImageUrl());
                ps.setStatus(1);
                productSkuMapper.insert(ps);
                skuStock += ps.getStock();
                if (minPrice == null || sku.getPrice().compareTo(minPrice) < 0) {
                    minPrice = sku.getPrice();
                }
            }
            product.setPrice(minPrice != null ? minPrice : product.getPrice());
            product.setStock(skuStock);
            productMapper.updateById(product);
        }

        return detail(id);
    }

    private void collectChildIds(Long parentId, java.util.List<Long> result) {
        java.util.List<Category> children = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().eq(Category::getParentId, parentId));
        for (Category child : children) {
            result.add(child.getId());
            collectChildIds(child.getId(), result);
        }
    }

    public void deleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) throw new BusinessException(404, "商品不存在");
        product.setStatus(0);
        productMapper.updateById(product);
    }
}
