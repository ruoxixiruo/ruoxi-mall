package com.ruoximall.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_product_review")
@Schema(description = "商品评价")
public class ProductReview {

    @Schema(description = "评价ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "父评价ID(管理员回复用)")
    private Long parentId;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "评分: 1-5")
    private Integer rating;

    @Schema(description = "点赞数")
    private Integer likesCount;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
