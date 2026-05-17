package com.ruoximall.module.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.coupon.dto.CouponVO;
import com.ruoximall.module.coupon.entity.Coupon;
import com.ruoximall.module.coupon.entity.UserCoupon;
import com.ruoximall.module.coupon.mapper.CouponMapper;
import com.ruoximall.module.coupon.mapper.UserCouponMapper;
import com.ruoximall.module.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Long userId, Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() == 0) {
            throw new BusinessException(404, "优惠券不存在或已下架");
        }
        if (coupon.getEndTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "优惠券已过期");
        }
        if (coupon.getTotalQty() > 0 && coupon.getUsedQty() >= coupon.getTotalQty()) {
            throw new BusinessException(400, "优惠券已抢光");
        }

        // 检查是否已领取
        Long count = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId));
        if (count > 0) {
            throw new BusinessException(400, "已领取过该优惠券");
        }

        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus(0);
        userCouponMapper.insert(uc);

        couponMapper.incrementUsedQty(couponId);
    }

    @Override
    public List<CouponVO> listMyCoupons(Long userId) {
        List<UserCoupon> list = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .orderByDesc(UserCoupon::getCreatedAt));

        return list.stream().map(uc -> {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null) return null;
            // 自动标记过期
            if (uc.getStatus() == 0 && coupon.getEndTime().isBefore(LocalDateTime.now())) {
                uc.setStatus(2);
                userCouponMapper.updateById(uc);
            }
            return toVO(uc, coupon);
        }).filter(v -> v != null).toList();
    }

    @Override
    public List<Coupon> listClaimable() {
        return couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getStatus, 1)
                        .gt(Coupon::getEndTime, LocalDateTime.now())
                        .apply("(total_qty = 0 OR used_qty < total_qty)")
                        .orderByDesc(Coupon::getCreatedAt));
    }

    @Override
    public List<CouponVO> listAvailable(Long userId, BigDecimal orderAmount) {
        return listMyCoupons(userId).stream()
                .filter(c -> c.getStatus() == 0)
                .filter(c -> orderAmount.compareTo(c.getMinAmount()) >= 0)
                .toList();
    }

    private CouponVO toVO(UserCoupon uc, Coupon c) {
        return CouponVO.builder()
                .id(uc.getId())
                .couponId(c.getId())
                .name(c.getName())
                .type(c.getType())
                .value(c.getValue())
                .minAmount(c.getMinAmount())
                .endTime(c.getEndTime())
                .status(uc.getStatus())
                .build();
    }
}
