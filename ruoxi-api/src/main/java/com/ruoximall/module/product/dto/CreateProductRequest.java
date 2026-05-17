package com.ruoximall.module.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "创建/更新商品请求")
@Data
public class CreateProductRequest {

    @Schema(description = "分类ID")
    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @Schema(description = "商品标题")
    @NotBlank(message = "商品标题不能为空")
    @Size(max = 60, message = "商品标题不能超过60个字符")
    private String name;

    @Schema(description = "商品简述")
    private String description;

    @Schema(description = "详情页富文本HTML")
    private String detailHtml;

    @Schema(description = "默认价格（有SKU时可不填）")
    private BigDecimal price;

    @Schema(description = "默认库存（有SKU时可不填）")
    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;

    @Schema(description = "封面图URL")
    private String imageUrl;

    @Schema(description = "规格属性名称(逗号分隔)")
    private String specNames;

    @Schema(description = "图片列表")
    private List<ImageReq> images;

    @Schema(description = "规格SKU列表")
    private List<SkuReq> skus;

    @Data
    public static class ImageReq {
        @Schema(description = "图片URL")
        private String imageUrl;
        @Schema(description = "是否主图")
        private Integer isMain;
        @Schema(description = "排序")
        private Integer sortOrder;
    }

    @Data
    public static class SkuReq {
        @Schema(description = "规格名称")
        private String name;
        @Schema(description = "SKU价格")
        private BigDecimal price;
        @Schema(description = "SKU库存")
        @Min(value = 0, message = "库存不能小于0")
        private Integer stock;
        @Schema(description = "SKU编码")
        private String skuCode;
        @Schema(description = "SKU图片URL")
        private String imageUrl;
    }
}
