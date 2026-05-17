package com.ruoximall.module.coupon.controller;

import com.ruoximall.common.Result;
import com.ruoximall.module.coupon.dto.CouponVO;
import com.ruoximall.module.coupon.entity.Coupon;
import com.ruoximall.module.coupon.service.CouponService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "优惠券模块", description = "优惠券领取与查询")
@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @Operation(summary = "领取优惠券")
    @PostMapping("/{couponId}/receive")
    public Result<?> receive(@Parameter(description = "优惠券ID") @PathVariable Long couponId) {
        Long userId = UserContext.getCurrentUserId();
        couponService.receive(userId, couponId);
        return Result.success();
    }

    @Operation(summary = "领取中心——可领取优惠券列表")
    @GetMapping("/center")
    public Result<List<Coupon>> center() {
        return Result.success(couponService.listClaimable());
    }

    @Operation(summary = "我的优惠券列表")
    @GetMapping
    public Result<List<CouponVO>> list() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(couponService.listMyCoupons(userId));
    }

    @Operation(summary = "获取可用优惠券(下单时调用)")
    @GetMapping("/available")
    public Result<List<CouponVO>> available(@Parameter(description = "订单金额") @RequestParam BigDecimal amount) {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(couponService.listAvailable(userId, amount));
    }
}
