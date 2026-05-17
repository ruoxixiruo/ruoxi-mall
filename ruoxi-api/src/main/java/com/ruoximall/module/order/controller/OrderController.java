package com.ruoximall.module.order.controller;

import com.ruoximall.common.PageResult;
import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.order.dto.OrderVO;
import com.ruoximall.module.order.service.OrderService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "订单模块", description = "订单创建、查询、取消")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单（结算购物车）")
    @PostMapping
    public Result<OrderVO> create(
            @Parameter(description = "用户优惠券ID") @RequestParam(required = false) Long userCouponId,
            @Parameter(description = "地址ID") @RequestParam(required = false) Long addressId) {
        Long userId = UserContext.getCurrentUserId();
        OrderVO order = orderService.create(userId, userCouponId, addressId);
        return Result.success(order);
    }

    @Operation(summary = "订单列表(可选按状态筛选)")
    @GetMapping
    public Result<PageResult<OrderVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "订单状态: 0=待支付,1=已支付,2=已发货,3=已完成,4=已取消") @RequestParam(required = false) Integer status) {
        Long userId = UserContext.getCurrentUserId();
        PageResult<OrderVO> result = orderService.list(userId, page, size, status);
        return Result.success(result);
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        OrderVO order = orderService.detail(userId, id);
        return Result.success(order);
    }

    @Operation(summary = "支付订单")
    @PutMapping("/{id}/pay")
    public Result<?> pay(@Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        orderService.pay(userId, id);
        return Result.success();
    }

    @Operation(summary = "发货（管理员）")
    @PutMapping("/{id}/ship")
    public Result<?> ship(@Parameter(description = "订单ID") @PathVariable Long id) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        orderService.ship(id);
        return Result.success();
    }

    @Operation(summary = "确认完成")
    @PutMapping("/{id}/complete")
    public Result<?> complete(@Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        orderService.complete(userId, id);
        return Result.success();
    }

    @Operation(summary = "删除已取消的订单")
    @DeleteMapping("/{id}")
    public Result<?> delete(@Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        orderService.deleteCancelled(userId, id);
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        orderService.cancel(userId, id);
        return Result.success();
    }
}
