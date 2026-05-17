package com.ruoximall.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.order.entity.OrderItem;
import com.ruoximall.module.order.mapper.OrderItemMapper;
import com.ruoximall.module.product.dto.ReviewVO;
import com.ruoximall.module.product.entity.ProductReview;
import com.ruoximall.module.product.entity.ReviewLike;
import com.ruoximall.module.product.mapper.ProductReviewMapper;
import com.ruoximall.module.product.mapper.ReviewLikeMapper;
import com.ruoximall.module.product.service.ReviewService;
import com.ruoximall.module.user.entity.User;
import com.ruoximall.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ProductReviewMapper reviewMapper;
    private final ReviewLikeMapper likeMapper;
    private final UserMapper userMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    public List<ReviewVO> listByProduct(Long productId, Long currentUserId) {
        // 主评价（非回复）
        List<ProductReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<ProductReview>()
                        .eq(ProductReview::getProductId, productId)
                        .isNull(ProductReview::getParentId)
                        .orderByDesc(ProductReview::getCreatedAt));

        // 回复
        Set<Long> parentIds = new HashSet<>();
        for (var r : reviews) parentIds.add(r.getId());
        Map<Long, List<ProductReview>> replyMap = new HashMap<>();
        if (!parentIds.isEmpty()) {
            List<ProductReview> replies = reviewMapper.selectList(
                    new LambdaQueryWrapper<ProductReview>()
                            .in(ProductReview::getParentId, parentIds)
                            .orderByAsc(ProductReview::getCreatedAt));
            for (var reply : replies) {
                replyMap.computeIfAbsent(reply.getParentId(), k -> new ArrayList<>()).add(reply);
            }
        }

        // 当前用户点赞
        Set<Long> likedIds = new HashSet<>();
        if (currentUserId != null) {
            List<Long> allIds = new ArrayList<>();
            for (var r : reviews) allIds.add(r.getId());
            replyMap.values().forEach(list -> list.forEach(r -> allIds.add(r.getId())));
            if (!allIds.isEmpty()) {
                List<ReviewLike> likes = likeMapper.selectList(
                        new LambdaQueryWrapper<ReviewLike>()
                                .eq(ReviewLike::getUserId, currentUserId)
                                .in(ReviewLike::getReviewId, allIds));
                likes.forEach(l -> likedIds.add(l.getReviewId()));
            }
        }

        // 用户名缓存
        Map<Long, String> userMap = new HashMap<>();

        return reviews.stream().map(r -> {
            userMap.computeIfAbsent(r.getUserId(), uid -> {
                User u = userMapper.selectById(uid);
                return u != null ? u.getUsername() : "未知";
            });
            var vo = ReviewVO.builder()
                    .id(r.getId()).productId(r.getProductId()).userId(r.getUserId())
                    .username(userMap.get(r.getUserId()))
                    .content(r.getContent()).rating(r.getRating())
                    .likesCount(r.getLikesCount() != null ? r.getLikesCount() : 0)
                    .liked(likedIds.contains(r.getId()))
                    .createdAt(r.getCreatedAt())
                    .build();
            List<ProductReview> replies = replyMap.get(r.getId());
            if (replies != null) {
                vo.setReplies(replies.stream().map(rp -> {
                    userMap.computeIfAbsent(rp.getUserId(), uid -> {
                        User u = userMapper.selectById(uid);
                        return u != null ? u.getUsername() : "管理员";
                    });
                    return ReviewVO.builder()
                            .id(rp.getId()).userId(rp.getUserId())
                            .username(userMap.get(rp.getUserId()))
                            .content(rp.getContent()).likesCount(rp.getLikesCount() != null ? rp.getLikesCount() : 0)
                            .liked(likedIds.contains(rp.getId()))
                            .createdAt(rp.getCreatedAt())
                            .build();
                }).toList());
            }
            return vo;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> create(Long userId, Long productId, String content, Integer rating) {
        // 检查是否购买过
        boolean purchased = orderItemMapper.selectCount(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getProductId, productId)
                        .inSql(OrderItem::getOrderId,
                                "SELECT id FROM t_order WHERE user_id = " + userId + " AND status = 3")
        ) > 0;
        if (!purchased) {
            throw new BusinessException(400, "购买后才能评价");
        }
        ProductReview r = new ProductReview();
        r.setProductId(productId);
        r.setUserId(userId);
        r.setContent(content);
        r.setRating(rating != null ? rating : 5);
        r.setLikesCount(0);
        reviewMapper.insert(r);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long userId, Long reviewId) {
        boolean exists = likeMapper.selectCount(
                new LambdaQueryWrapper<ReviewLike>()
                        .eq(ReviewLike::getReviewId, reviewId)
                        .eq(ReviewLike::getUserId, userId)) > 0;
        if (exists) {
            // 取消点赞
            likeMapper.delete(new LambdaQueryWrapper<ReviewLike>()
                    .eq(ReviewLike::getReviewId, reviewId)
                    .eq(ReviewLike::getUserId, userId));
            reviewMapper.decrementLikes(reviewId);
        } else {
            ReviewLike l = new ReviewLike();
            l.setReviewId(reviewId);
            l.setUserId(userId);
            likeMapper.insert(l);
            reviewMapper.incrementLikes(reviewId);
        }
    }

    @Override
    public void unlike(Long userId, Long reviewId) {
        like(userId, reviewId); // 复用 toggle 逻辑
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminReply(Long adminId, Long reviewId, String content) {
        ProductReview parent = reviewMapper.selectById(reviewId);
        if (parent == null || parent.getParentId() != null) {
            throw new BusinessException(400, "只能对主评价回复");
        }
        ProductReview reply = new ProductReview();
        reply.setProductId(parent.getProductId());
        reply.setUserId(adminId);
        reply.setParentId(reviewId);
        reply.setContent(content);
        reply.setLikesCount(0);
        reviewMapper.insert(reply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appendReview(Long userId, Long productId, String content) {
        ProductReview exist = reviewMapper.selectOne(
                new LambdaQueryWrapper<ProductReview>()
                        .eq(ProductReview::getProductId, productId)
                        .eq(ProductReview::getUserId, userId)
                        .isNull(ProductReview::getParentId));
        if (exist == null) {
            throw new BusinessException(400, "请先发表初始评价");
        }
        String newContent = exist.getContent() + "\n\n【追评】" + content;
        exist.setContent(newContent);
        exist.setUpdatedAt(java.time.LocalDateTime.now());
        reviewMapper.updateById(exist);
    }
}
