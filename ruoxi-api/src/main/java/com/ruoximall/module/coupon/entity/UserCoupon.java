package com.ruoximall.module.coupon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoximall.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user_coupon")
@Schema(description = "用户优惠券")
public class UserCoupon extends BaseEntity {

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "优惠券ID")
    private Long couponId;

    @Schema(description = "状态: 0=未使用, 1=已使用, 2=已过期")
    private Integer status;

    @Schema(description = "使用的订单ID")
    private Long orderId;

    @Schema(description = "使用时间")
    private LocalDateTime usedTime;
}
