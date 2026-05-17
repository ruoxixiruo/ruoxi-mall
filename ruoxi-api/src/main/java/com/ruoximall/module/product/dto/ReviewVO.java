package com.ruoximall.module.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "评价信息")
public class ReviewVO {

    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "评分: 1-5")
    private Integer rating;

    @Schema(description = "点赞数")
    private Integer likesCount;

    @Schema(description = "当前用户是否已点赞")
    private Boolean liked;

    @Schema(description = "管理员回复列表")
    private List<ReviewVO> replies;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
