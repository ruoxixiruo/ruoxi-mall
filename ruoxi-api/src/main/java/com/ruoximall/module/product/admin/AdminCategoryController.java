package com.ruoximall.module.product.admin;

import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.product.entity.Category;
import com.ruoximall.module.product.mapper.CategoryMapper;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理后台", description = "分类管理（仅管理员）")
@RestController
@RequestMapping("/admin/category")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryMapper categoryMapper;

    @Operation(summary = "分类列表")
    @GetMapping
    public Result<List<Category>> list() {
        return Result.success(categoryMapper.selectList(null));
    }

    @Operation(summary = "创建分类")
    @PostMapping
    public Result<Category> create(@RequestBody CreateCategoryReq req) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        Category cat = new Category();
        cat.setParentId(req.getParentId() != null ? req.getParentId() : 0);
        cat.setName(req.getName());
        cat.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        categoryMapper.insert(cat);
        return Result.success(cat);
    }

    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody CreateCategoryReq req) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        Category cat = categoryMapper.selectById(id);
        if (cat == null) throw new BusinessException(404, "分类不存在");
        cat.setName(req.getName());
        cat.setParentId(req.getParentId() != null ? req.getParentId() : 0);
        cat.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        categoryMapper.updateById(cat);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        categoryMapper.deleteById(id);
        return Result.success();
    }

    @Data
    public static class CreateCategoryReq {
        private String name;
        private Long parentId;
        private Integer sortOrder;
    }
}
