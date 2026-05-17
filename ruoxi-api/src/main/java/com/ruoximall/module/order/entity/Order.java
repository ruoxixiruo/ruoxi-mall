package com.ruoximall.module.order.entity;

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
@TableName("t_order")
@Schema(description = "订单")
public class Order extends BaseEntity {

    @Schema(description = "订单ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "订单总金额")
    private BigDecimal totalPrice;

    @Schema(description = "0=待支付, 1=已支付, 2=已发货, 3=已完成, 4=已取消")
    private Integer status;

    @Schema(description = "收件人姓名")
    private String receiver;

    @Schema(description = "收件人电话")
    private String phone;

    @Schema(description = "收件地址")
    private String address;

    @Schema(description = "使用的用户优惠券ID")
    private Long userCouponId;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;
}
