package com.ruoximall.module.coupon.service;

import com.ruoximall.module.coupon.dto.CouponVO;
import com.ruoximall.module.coupon.entity.Coupon;

import java.util.List;

public interface CouponService {

    /** 领取优惠券 */
    void receive(Long userId, Long couponId);

    /** 我的优惠券列表 */
    List<CouponVO> listMyCoupons(Long userId);

    /** 获取可用优惠券(用于下单) */
    List<CouponVO> listAvailable(Long userId, java.math.BigDecimal orderAmount);

    /** 领取中心——可领取的优惠券列表 */
    List<Coupon> listClaimable();
}
