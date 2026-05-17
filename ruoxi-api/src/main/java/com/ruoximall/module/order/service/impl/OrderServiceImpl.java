package com.ruoximall.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoximall.common.PageResult;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.cart.entity.CartItem;
import com.ruoximall.module.cart.mapper.CartMapper;
import com.ruoximall.module.coupon.entity.Coupon;
import com.ruoximall.module.coupon.entity.UserCoupon;
import com.ruoximall.module.coupon.mapper.CouponMapper;
import com.ruoximall.module.coupon.mapper.UserCouponMapper;
import com.ruoximall.module.order.dto.OrderVO;
import com.ruoximall.module.order.entity.Order;
import com.ruoximall.module.order.entity.OrderItem;
import com.ruoximall.module.order.mapper.OrderItemMapper;
import com.ruoximall.module.order.mapper.OrderMapper;
import com.ruoximall.module.order.converter.OrderConverter;
import com.ruoximall.module.order.service.OrderService;
import com.ruoximall.module.product.entity.Product;
import com.ruoximall.module.product.entity.ProductSku;
import com.ruoximall.module.product.mapper.ProductMapper;
import com.ruoximall.module.product.mapper.ProductSkuMapper;
import com.ruoximall.module.user.entity.Address;
import com.ruoximall.module.user.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final AddressMapper addressMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(Long userId, Long userCouponId, Long addressId) {
        // 1. 查询购物车选中商品
        List<CartItem> cartItems = cartMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getSelected, 1));
        if (cartItems.isEmpty()) {
            throw new BusinessException(400, "购物车中没有选中的商品");
        }

        // 2. 计算总价并校验库存（有 SKU 则用 SKU 价格和库存）
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            Product product = productMapper.selectById(ci.getProductId());
            if (product == null || product.getStatus() == 0) {
                throw new BusinessException(400, "商品 " + ci.getProductId() + " 已下架");
            }

            BigDecimal itemPrice;
            int itemStock;
            if (ci.getSkuId() != null) {
                ProductSku sku = productSkuMapper.selectById(ci.getSkuId());
                if (sku == null) throw new BusinessException(400, "SKU不存在");
                itemPrice = sku.getPrice();
                itemStock = sku.getStock();
            } else {
                itemPrice = product.getPrice();
                itemStock = product.getStock();
            }
            if (itemStock < ci.getQuantity()) {
                throw new BusinessException(400, product.getName() + " 库存不足");
            }
            totalPrice = totalPrice.add(itemPrice.multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        // 3. 使用优惠券
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (userCouponId != null) {
            UserCoupon uc = userCouponMapper.selectById(userCouponId);
            if (uc == null || !uc.getUserId().equals(userId)) {
                throw new BusinessException(400, "优惠券不存在");
            }
            if (uc.getStatus() != 0) {
                throw new BusinessException(400, "优惠券已使用或已过期");
            }
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null || coupon.getStatus() == 0) {
                throw new BusinessException(400, "优惠券已失效");
            }
            if (coupon.getEndTime().isBefore(java.time.LocalDateTime.now())) {
                throw new BusinessException(400, "优惠券已过期");
            }
            if (totalPrice.compareTo(coupon.getMinAmount()) < 0) {
                throw new BusinessException(400, "未达到优惠券最低消费金额");
            }

            if (coupon.getType() == 1) {
                // 满减
                discountAmount = coupon.getValue();
            } else if (coupon.getType() == 2) {
                // 折扣
                discountAmount = totalPrice.multiply(BigDecimal.ONE.subtract(coupon.getValue()));
            }

            // 折扣不能超过订单总价
            if (discountAmount.compareTo(totalPrice) > 0) {
                discountAmount = totalPrice;
            }

            // 标记优惠券已使用
            uc.setStatus(1);
            uc.setOrderId(null); // 先设为 null，插入订单后再更新
            uc.setUsedTime(java.time.LocalDateTime.now());
            userCouponMapper.updateById(uc);
        }

        BigDecimal payAmount = totalPrice.subtract(discountAmount);

        // 4. 获取地址
        Address address = null;
        if (addressId != null) {
            address = addressMapper.selectById(addressId);
        }
        if (address == null) {
            address = addressMapper.selectOne(
                    new LambdaQueryWrapper<Address>()
                            .eq(Address::getUserId, userId)
                            .eq(Address::getIsDefault, 1));
        }

        // 5. 创建订单
        Order order = new Order();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setUserCouponId(userCouponId);
        order.setStatus(0);
        if (address != null) {
            order.setReceiver(address.getReceiver());
            order.setPhone(address.getPhone());
            order.setAddress(address.getProvince() + address.getCity()
                    + address.getDistrict() + address.getDetail());
        }
        orderMapper.insert(order);

        // 回填优惠券的 orderId
        if (userCouponId != null) {
            UserCoupon uc = userCouponMapper.selectById(userCouponId);
            uc.setOrderId(order.getId());
            userCouponMapper.updateById(uc);
        }

        // 6. 创建订单明细 + 清空购物车（库存已在加购时扣减）
        for (CartItem ci : cartItems) {
            Product product = productMapper.selectById(ci.getProductId());

            BigDecimal itemPrice;
            String skuName = null;
            if (ci.getSkuId() != null) {
                ProductSku sku = productSkuMapper.selectById(ci.getSkuId());
                itemPrice = sku.getPrice();
                skuName = sku.getName();
            } else {
                itemPrice = product.getPrice();
            }

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setSkuId(ci.getSkuId());
            item.setProductName(product.getName() + (skuName != null ? " (" + skuName + ")" : ""));
            item.setPrice(itemPrice);
            item.setQuantity(ci.getQuantity());
            orderItemMapper.insert(item);

            // 直接删除购物车条目（不走 CartService.remove，避免重复释放库存）
            cartMapper.deleteById(ci.getId());
        }

        return toVO(order);
    }

    @Override
    public PageResult<OrderVO> list(Long userId, Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreatedAt);
        Page<Order> pageResult = orderMapper.selectPage(new Page<>(page, size), wrapper);

        var records = pageResult.getRecords().stream()
                .map(this::toVO)
                .toList();

        return new PageResult<>(records, pageResult.getTotal(), page, size);
    }

    @Override
    public OrderVO detail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(400, "只能取消待支付订单");
        }

        order.setStatus(4);
        orderMapper.updateById(order);

        // 恢复库存（原子更新，避免并发问题）
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem oi : items) {
            if (oi.getSkuId() != null) {
                productSkuMapper.deductStock(oi.getSkuId(), -oi.getQuantity());
            } else {
                productMapper.deductStock(oi.getProductId(), -oi.getQuantity());
            }
        }

        // 退还优惠券
        if (order.getUserCouponId() != null) {
            UserCoupon uc = userCouponMapper.selectById(order.getUserCouponId());
            if (uc != null && uc.getStatus() == 1) {
                uc.setStatus(0);
                uc.setOrderId(null);
                uc.setUsedTime(null);
                userCouponMapper.updateById(uc);
            }
        }
    }

    @Override
    public void pay(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(400, "只能支付待支付订单");
        }
        order.setStatus(1);
        orderMapper.updateById(order);
    }

    @Override
    public void ship(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException(400, "只能发货已支付订单");
        }
        order.setStatus(2);
        orderMapper.updateById(order);
    }

    @Override
    public void complete(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException(400, "只能完成已发货订单");
        }
        order.setStatus(3);
        orderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCancelled(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 4) {
            throw new BusinessException(400, "只能删除已取消的订单");
        }
        orderItemMapper.delete(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        orderMapper.deleteById(orderId);
    }

    private OrderVO toVO(Order order) {
        OrderVO vo = OrderConverter.INSTANCE.toVO(order);
        vo.setStatusText(switch (order.getStatus()) {
            case 0 -> "待支付"; case 1 -> "已支付";
            case 2 -> "已发货"; case 3 -> "已完成";
            case 4 -> "已取消"; default -> "未知";
        });
        vo.setUserCouponId(order.getUserCouponId());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPayAmount(order.getPayAmount());

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(i -> OrderVO.OrderItemVO.builder()
                .productId(i.getProductId())
                .productName(i.getProductName())
                .price(i.getPrice())
                .quantity(i.getQuantity())
                .build()).toList());

        return vo;
    }
}
