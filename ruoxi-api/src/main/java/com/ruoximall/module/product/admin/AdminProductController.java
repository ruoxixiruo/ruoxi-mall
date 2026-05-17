package com.ruoximall.module.product.admin;

import com.ruoximall.common.PageResult;
import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.common.service.FileService;
import com.ruoximall.module.product.dto.CreateProductRequest;
import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.entity.Product;
import com.ruoximall.module.product.entity.ProductSku;
import com.ruoximall.module.product.mapper.ProductMapper;
import com.ruoximall.module.product.mapper.ProductSkuMapper;
import com.ruoximall.module.product.service.ProductService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "管理后台", description = "商品管理（仅管理员）")
@RestController
@RequestMapping("/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final FileService fileService;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    @Operation(summary = "商品列表（含所有状态和SKU）")
    @GetMapping
    public Result<PageResult<ProductVO>> listProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        return Result.success(productService.adminList(page, size, categoryId, keyword));
    }

    @Operation(summary = "创建商品")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ProductVO> create(
            @Parameter(description = "商品信息JSON") @Valid @RequestPart("data") CreateProductRequest req,
            @Parameter(description = "封面图文件") @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        if (coverImage != null && !coverImage.isEmpty()) {
            String url = fileService.upload(coverImage, "product");
            req.setImageUrl(url);
        }
        return Result.success(productService.createProduct(req));
    }

    @Operation(summary = "更新商品")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ProductVO> update(
            @PathVariable Long id,
            @Parameter(description = "商品信息JSON") @Valid @RequestPart("data") CreateProductRequest req,
            @Parameter(description = "封面图文件") @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        if (coverImage != null && !coverImage.isEmpty()) {
            Product old = productMapper.selectById(id);
            if (old != null && old.getImageUrl() != null) {
                fileService.delete(old.getImageUrl());
            }
            String url = fileService.upload(coverImage, "product");
            req.setImageUrl(url);
        }
        return Result.success(productService.updateProduct(id, req));
    }

    @Operation(summary = "下架商品")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        productService.deleteProduct(id);
        return Result.success();
    }

    @Operation(summary = "商品上下架")
    @PutMapping("/{id}/status")
    public Result<?> toggleProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        Product p = productMapper.selectById(id);
        if (p == null) throw new BusinessException(404, "商品不存在");
        p.setStatus(status);
        productMapper.updateById(p);
        return Result.success();
    }

    @Operation(summary = "SKU上下架")
    @PutMapping("/sku/{skuId}/status")
    public Result<?> toggleSkuStatus(@PathVariable Long skuId, @RequestParam Integer status) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        ProductSku sku = productSkuMapper.selectById(skuId);
        if (sku == null) throw new BusinessException(404, "SKU不存在");
        sku.setStatus(status);
        productSkuMapper.updateById(sku);
        return Result.success();
    }
}
