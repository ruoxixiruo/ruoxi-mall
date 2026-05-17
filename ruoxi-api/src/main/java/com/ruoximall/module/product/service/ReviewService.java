package com.ruoximall.module.product.service;

import com.ruoximall.common.Result;
import com.ruoximall.module.product.dto.ReviewVO;

import java.util.List;

public interface ReviewService {

    List<ReviewVO> listByProduct(Long productId, Long currentUserId);

    Result<?> create(Long userId, Long productId, String content, Integer rating);

    void like(Long userId, Long reviewId);

    void unlike(Long userId, Long reviewId);

    void adminReply(Long adminId, Long reviewId, String content);

    void appendReview(Long userId, Long productId, String content);
}
