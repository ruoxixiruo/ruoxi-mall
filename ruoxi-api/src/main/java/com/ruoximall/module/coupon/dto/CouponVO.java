package com.ruoximall.module.coupon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "优惠券信息")
public class CouponVO {

    @Schema(description = "用户优惠券ID")
    private Long id;

    @Schema(description = "优惠券ID")
    private Long couponId;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "类型: 1=满减, 2=折扣")
    private Integer type;

    @Schema(description = "优惠值")
    private BigDecimal value;

    @Schema(description = "最低消费金额")
    private BigDecimal minAmount;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "状态: 0=未使用, 1=已使用, 2=已过期")
    private Integer status;
}
