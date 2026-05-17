package com.ruoximall.module.product.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoximall.module.order.entity.OrderItem;
import com.ruoximall.module.order.mapper.OrderItemMapper;
import com.ruoximall.module.order.mapper.OrderMapper;
import com.ruoximall.module.order.entity.Order;
import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.entity.Product;
import com.ruoximall.module.product.mapper.ProductMapper;
import com.ruoximall.module.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendService {

    private final ProductService productService;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    /** 为指定用户推荐商品（最多8个） */
    public List<ProductVO> recommendForUser(Long userId, int limit) {
        // 1. 获取用户购买过的分类
        Set<Long> categoryIds = getUserBoughtCategories(userId);

        List<Long> recommendedIds = new ArrayList<>();

        if (!categoryIds.isEmpty()) {
            // 2. 同分类热门：已买分类中销量最高的商品
            List<Product> sameCategory = productMapper.selectList(
                    new LambdaQueryWrapper<Product>()
                            .in(Product::getCategoryId, categoryIds)
                            .eq(Product::getStatus, 1)
                            .orderByDesc(Product::getCreatedAt)
                            .last("LIMIT " + (limit * 2)));
            recommendedIds.addAll(sameCategory.stream().map(Product::getId).toList());
        }

        // 3. 全站热门补充
        if (recommendedIds.size() < limit) {
            List<Product> popular = getPopularProducts(limit * 2);
            for (Product p : popular) {
                if (recommendedIds.size() >= limit) break;
                if (!recommendedIds.contains(p.getId())) {
                    recommendedIds.add(p.getId());
                }
            }
        }

        // 4. 去重后取前 limit
        return recommendedIds.stream()
                .distinct()
                .limit(limit)
                .map(productService::detail)
                .toList();
    }

    /** 关联推荐：看了还看 / 买了还买 */
    public List<ProductVO> recommendRelated(Long productId, int limit) {
        Product product = productMapper.selectById(productId);
        if (product == null) return List.of();

        // 1. 同分类商品
        List<Product> related = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getCategoryId, product.getCategoryId())
                        .eq(Product::getStatus, 1)
                        .ne(Product::getId, productId)
                        .orderByDesc(Product::getCreatedAt));

        // 2. 买了该商品的人也买了什么
        List<Long> boughtTogetherIds = getBoughtTogetherProducts(productId);

        // 3. 合并：先放"买了又买"，再放同分类
        List<Long> merged = new ArrayList<>();
        merged.addAll(boughtTogetherIds);
        for (Product p : related) {
            if (!merged.contains(p.getId())) {
                merged.add(p.getId());
            }
        }

        return merged.stream()
                .limit(limit)
                .map(id -> {
                    try { return productService.detail(id); } catch (Exception e) { return null; }
                })
                .filter(Objects::nonNull)
                .toList();
    }

    /** 热门推荐（销量排行） */
    public List<ProductVO> recommendHot(int limit) {
        return getPopularProducts(limit).stream()
                .map(p -> productService.detail(p.getId()))
                .toList();
    }

    // ---- 私有方法 ----

    private Set<Long> getUserBoughtCategories(Long userId) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .ne(Order::getStatus, 4));
        if (orders.isEmpty()) return Set.of();

        Set<Long> productIds = new HashSet<>();
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            items.forEach(i -> productIds.add(i.getProductId()));
        }

        if (productIds.isEmpty()) return Set.of();
        List<Product> products = productMapper.selectBatchIds(productIds);
        return products.stream().map(Product::getCategoryId).collect(Collectors.toSet());
    }

    private List<Product> getPopularProducts(int limit) {
        // 按订单明细中 product_id 出现次数排序
        List<OrderItem> allItems = orderItemMapper.selectList(null);
        Map<Long, Long> productCount = allItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getProductId, Collectors.counting()));

        List<Long> topIds = productCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();

        if (topIds.isEmpty()) return List.of();
        return productMapper.selectBatchIds(topIds).stream()
                .filter(p -> p.getStatus() == 1)
                .toList();
    }

    private List<Long> getBoughtTogetherProducts(Long productId) {
        // 找到包含该商品的订单
        List<OrderItem> itemsWithProduct = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getProductId, productId));
        Set<Long> orderIds = itemsWithProduct.stream().map(OrderItem::getOrderId).collect(Collectors.toSet());

        if (orderIds.isEmpty()) return List.of();

        // 找到这些订单中的其他商品，计数
        List<OrderItem> sameOrderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds));
        Map<Long, Long> countMap = sameOrderItems.stream()
                .filter(i -> !i.getProductId().equals(productId))
                .collect(Collectors.groupingBy(OrderItem::getProductId, Collectors.counting()));

        return countMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .toList();
    }
}
