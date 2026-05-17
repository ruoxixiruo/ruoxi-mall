package com.ruoximall.module.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "订单信息")
@Data
@Builder
public class OrderVO {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "订单总金额")
    private BigDecimal totalPrice;

    @Schema(description = "状态: 0=待支付,1=已支付,2=已发货,3=已完成,4=已取消")
    private Integer status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "收件人姓名")
    private String receiver;

    @Schema(description = "收件人电话")
    private String phone;

    @Schema(description = "收件地址")
    private String address;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "使用的用户优惠券ID")
    private Long userCouponId;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "下单时间")
    private LocalDateTime createdAt;

    @Schema(description = "订单明细列表")
    private List<OrderItemVO> items;

    @Data
    @Builder
    @Schema(description = "订单明细")
    public static class OrderItemVO {
        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "商品名称(下单快照)")
        private String productName;

        @Schema(description = "购买单价")
        private BigDecimal price;

        @Schema(description = "购买数量")
        private Integer quantity;
    }
}
