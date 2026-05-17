package com.ruoximall.module.coupon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoximall.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_coupon")
@Schema(description = "优惠券")
public class Coupon extends BaseEntity {

    @Schema(description = "优惠券ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "类型: 1=满减, 2=折扣")
    private Integer type;

    @Schema(description = "优惠值(满减金额或折扣率)")
    private BigDecimal value;

    @Schema(description = "最低消费金额")
    private BigDecimal minAmount;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "发放总量")
    private Integer totalQty;

    @Schema(description = "已领取数量")
    private Integer usedQty;

    @Schema(description = "状态: 1=启用, 0=禁用")
    private Integer status;
}
