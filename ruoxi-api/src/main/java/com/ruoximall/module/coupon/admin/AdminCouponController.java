package com.ruoximall.module.coupon.admin;

import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.coupon.entity.Coupon;
import com.ruoximall.module.coupon.mapper.CouponMapper;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "管理后台", description = "优惠券管理（仅管理员）")
@RestController
@RequestMapping("/admin/coupon")
@RequiredArgsConstructor
public class AdminCouponController {

    private final CouponMapper couponMapper;

    @Operation(summary = "优惠券列表")
    @GetMapping
    public Result<List<Coupon>> list() {
        return Result.success(couponMapper.selectList(null));
    }

    @Operation(summary = "创建优惠券")
    @PostMapping
    public Result<Coupon> create(@RequestBody CreateCouponReq req) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        Coupon c = new Coupon();
        c.setName(req.getName());
        c.setType(req.getType());
        c.setValue(req.getValue());
        c.setMinAmount(req.getMinAmount() != null ? req.getMinAmount() : BigDecimal.ZERO);
        c.setStartTime(req.getStartTime());
        c.setEndTime(req.getEndTime());
        c.setTotalQty(req.getTotalQty() != null ? req.getTotalQty() : 0);
        c.setStatus(1);
        couponMapper.insert(c);
        return Result.success(c);
    }

    @Operation(summary = "更新优惠券")
    @PutMapping("/{id}")
    public Result<Coupon> update(@PathVariable Long id, @RequestBody CreateCouponReq req) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        Coupon c = couponMapper.selectById(id);
        if (c == null) throw new BusinessException(404, "优惠券不存在");
        c.setName(req.getName());
        c.setType(req.getType());
        c.setValue(req.getValue());
        c.setMinAmount(req.getMinAmount() != null ? req.getMinAmount() : BigDecimal.ZERO);
        c.setStartTime(req.getStartTime());
        c.setEndTime(req.getEndTime());
        c.setTotalQty(req.getTotalQty() != null ? req.getTotalQty() : 0);
        couponMapper.updateById(c);
        return Result.success(c);
    }

    @Operation(summary = "删除优惠券")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        couponMapper.deleteById(id);
        return Result.success();
    }

    @Data
    public static class CreateCouponReq {
        private String name;
        private Integer type;
        private BigDecimal value;
        private BigDecimal minAmount;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer totalQty;
    }
}
