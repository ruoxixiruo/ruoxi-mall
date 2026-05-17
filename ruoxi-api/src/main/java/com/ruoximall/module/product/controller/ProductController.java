package com.ruoximall.module.product.controller;

import com.ruoximall.common.PageResult;
import com.ruoximall.common.Result;
import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.entity.Category;
import com.ruoximall.module.product.mapper.CategoryMapper;
import com.ruoximall.module.product.recommend.RecommendService;
import com.ruoximall.module.product.service.ProductService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "商品模块", description = "商品浏览、搜索、详情、推荐")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final RecommendService recommendService;
    private final CategoryMapper categoryMapper;

    @Operation(summary = "分类列表")
    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.success(categoryMapper.selectList(null));
    }

    @Operation(summary = "商品列表（分页+筛选）")
    @GetMapping
    public Result<PageResult<ProductVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        PageResult<ProductVO> result = productService.list(page, size, categoryId, keyword);
        return Result.success(result);
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> detail(@Parameter(description = "商品ID") @PathVariable Long id) {
        ProductVO product = productService.detail(id);
        return Result.success(product);
    }

    @Operation(summary = "为你推荐（需登录，基于购买记录）")
    @GetMapping("/recommend")
    public Result<List<ProductVO>> recommend(
            @Parameter(description = "推荐数量") @RequestParam(defaultValue = "8") Integer limit) {
        Long userId = UserContext.getCurrentUserId();
        return Result.success(recommendService.recommendForUser(userId, limit));
    }

    @Operation(summary = "热门推荐")
    @GetMapping("/recommend/hot")
    public Result<List<ProductVO>> recommendHot(
            @Parameter(description = "推荐数量") @RequestParam(defaultValue = "8") Integer limit) {
        return Result.success(recommendService.recommendHot(limit));
    }

    @Operation(summary = "关联推荐（看了还看/买了还买）")
    @GetMapping("/{id}/recommend")
    public Result<List<ProductVO>> recommendRelated(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @Parameter(description = "推荐数量") @RequestParam(defaultValue = "6") Integer limit) {
        return Result.success(recommendService.recommendRelated(id, limit));
    }
}
