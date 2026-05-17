package com.ruoximall.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoximall.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_image")
@Schema(description = "商品图片")
public class ProductImage extends BaseEntity {

    @Schema(description = "图片ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "是否主图: 1=是, 0=否")
    private Integer isMain;

    @Schema(description = "排序序号")
    private Integer sortOrder;
}
