package com.ruoximall.module.product.controller;

import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.product.dto.ReviewVO;
import com.ruoximall.module.product.service.ReviewService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "商品评价", description = "评价列表/发表/点赞/回复")
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "商品评价列表")
    @GetMapping("/product/{productId}")
    public Result<List<ReviewVO>> list(@PathVariable Long productId) {
        Long userId = tryGetUserId();
        return Result.success(reviewService.listByProduct(productId, userId));
    }

    @Operation(summary = "发表评价（需购买）")
    @PostMapping
    public Result<?> create(@RequestBody CreateReviewReq req) {
        Long userId = UserContext.getCurrentUserId();
        return reviewService.create(userId, req.getProductId(), req.getContent(), req.getRating());
    }

    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/{reviewId}/like")
    public Result<?> like(@PathVariable Long reviewId) {
        Long userId = UserContext.getCurrentUserId();
        reviewService.like(userId, reviewId);
        return Result.success();
    }

    @Operation(summary = "追加评价")
    @PostMapping("/product/{productId}/append")
    public Result<?> append(@PathVariable Long productId, @RequestBody Map<String, String> body) {
        Long userId = UserContext.getCurrentUserId();
        reviewService.appendReview(userId, productId, body.get("content"));
        return Result.success();
    }

    @Operation(summary = "管理员回复评价")
    @PostMapping("/{reviewId}/reply")
    public Result<?> reply(@PathVariable Long reviewId, @RequestBody Map<String, String> body) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        reviewService.adminReply(UserContext.getCurrentUserId(), reviewId, body.get("content"));
        return Result.success();
    }

    private Long tryGetUserId() {
        try { return UserContext.getCurrentUserId(); } catch (Exception e) { return null; }
    }

    @Data
    public static class CreateReviewReq {
        private Long productId;
        private String content;
        private Integer rating;
    }
}
