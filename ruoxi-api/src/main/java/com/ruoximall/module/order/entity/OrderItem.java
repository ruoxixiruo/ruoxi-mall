package com.ruoximall.module.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("t_order_item")
@Schema(description = "订单明细")
public class OrderItem {

    @Schema(description = "明细ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "商品名称(下单快照)")
    private String productName;

    @Schema(description = "购买单价")
    private BigDecimal price;

    @Schema(description = "购买数量")
    private Integer quantity;
}
