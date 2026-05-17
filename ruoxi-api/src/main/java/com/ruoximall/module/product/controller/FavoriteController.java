package com.ruoximall.module.product.controller;

import com.ruoximall.common.Result;
import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.service.FavoriteService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "商品收藏", description = "收藏/取消收藏/收藏列表")
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "收藏/取消收藏")
    @PostMapping("/{productId}")
    public Result<Map<String, Boolean>> toggle(@PathVariable Long productId) {
        Long userId = UserContext.getCurrentUserId();
        favoriteService.toggle(userId, productId);
        boolean fav = favoriteService.isFavorited(userId, productId);
        return Result.success(Map.of("favorited", fav));
    }

    @Operation(summary = "收藏列表")
    @GetMapping
    public Result<List<ProductVO>> list() {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(favoriteService.list(userId));
    }

    @Operation(summary = "删除收藏")
    @DeleteMapping("/{productId}")
    public Result<?> remove(@PathVariable Long productId) {
        Long userId = UserContext.getCurrentUserId();
        favoriteService.remove(userId, productId);
        return Result.success();
    }
}
