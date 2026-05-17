package com.ruoximall.module.cart.controller;

import com.ruoximall.common.Result;
import com.ruoximall.module.cart.dto.CartVO;
import com.ruoximall.module.cart.service.CartService;
import com.ruoximall.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "购物车模块", description = "购物车增删改查")
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "添加到购物车")
    @PostMapping
    public Result<?> add(@Parameter(description = "商品ID") @RequestParam Long productId,
                         @Parameter(description = "SKU ID") @RequestParam(required = false) Long skuId,
                         @Parameter(description = "数量") @RequestParam(defaultValue = "1") Integer quantity) {
        Long userId = UserContext.getCurrentUserId();
        cartService.add(userId, productId, skuId, quantity);
        return Result.success();
    }

    @Operation(summary = "购物车列表")
    @GetMapping
    public Result<List<CartVO>> list() {
        Long userId = UserContext.getCurrentUserId();
        List<CartVO> items = cartService.list(userId);
        return Result.success(items);
    }

    @Operation(summary = "修改数量")
    @PutMapping("/{id}")
    public Result<?> updateQuantity(@Parameter(description = "购物车项ID") @PathVariable Long id,
                                    @Parameter(description = "新数量") @RequestParam Integer quantity) {
        Long userId = UserContext.getCurrentUserId();
        cartService.updateQuantity(userId, id, quantity);
        return Result.success();
    }

    @Operation(summary = "切换购物车项选中状态")
    @PutMapping("/{id}/select")
    public Result<?> toggleSelect(@Parameter(description = "购物车项ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        cartService.toggleSelect(userId, id);
        return Result.success();
    }

    @Operation(summary = "删除购物车项")
    @DeleteMapping("/{id}")
    public Result<?> remove(@Parameter(description = "购物车项ID") @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        cartService.remove(userId, id);
        return Result.success();
    }
}
