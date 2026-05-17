package com.ruoximall.module.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "购物车项")
@Data
@Builder
public class CartVO {

    @Schema(description = "购物车项ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "SKU规格名称")
    private String skuName;

    @Schema(description = "商品图片URL")
    private String productImage;

    @Schema(description = "SKU单价")
    private BigDecimal price;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "是否选中: 1=是, 0=否")
    private Integer selected;

    @Schema(description = "SKU库存")
    private Integer stock;
}
