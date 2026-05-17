package com.ruoximall.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoximall.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product_sku")
@Schema(description = "商品规格SKU")
public class ProductSku extends BaseEntity {

    @Schema(description = "SKU ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "规格名称(如:红色/L)")
    private String name;

    @Schema(description = "SKU价格")
    private BigDecimal price;

    @Schema(description = "SKU库存")
    private Integer stock;

    @Schema(description = "SKU编码")
    private String skuCode;

    @Schema(description = "SKU图片URL")
    private String imageUrl;

    @Schema(description = "状态: 1=上架, 0=下架")
    private Integer status;
}
