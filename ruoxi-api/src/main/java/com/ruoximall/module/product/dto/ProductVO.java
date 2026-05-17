package com.ruoximall.module.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "商品信息")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVO {

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "商品标题")
    private String name;

    @Schema(description = "商品简述")
    private String description;

    @Schema(description = "详情页富文本HTML")
    private String detailHtml;

    @Schema(description = "默认价格")
    private BigDecimal price;

    @Schema(description = "默认库存")
    private Integer stock;

    @Schema(description = "封面图URL")
    private String imageUrl;

    @Schema(description = "规格属性名称(逗号分隔)")
    private String specNames;

    @Schema(description = "状态: 1=上架, 0=下架")
    private Integer status;

    @Schema(description = "商品主图/详情图列表")
    private List<ImageVO> images;

    @Schema(description = "规格 SKU 列表")
    private List<SkuVO> skus;

    @Data
    @Builder
    @Schema(description = "商品图片")
    public static class ImageVO {
        @Schema(description = "图片ID")
        private Long id;

        @Schema(description = "图片URL")
        private String imageUrl;

        @Schema(description = "是否主图: 1=是, 0=否")
        private Integer isMain;

        @Schema(description = "排序序号")
        private Integer sortOrder;
    }

    @Data
    @Builder
    @Schema(description = "商品规格SKU")
    public static class SkuVO {
        @Schema(description = "SKU ID")
        private Long id;

        @Schema(description = "规格名称(如: 红色/L)")
        private String name;

        @Schema(description = "SKU价格")
        private BigDecimal price;

        @Schema(description = "SKU库存")
        private Integer stock;

        @Schema(description = "SKU编码")
        private String skuCode;

        @Schema(description = "SKU图片URL")
        private String imageUrl;

        @Schema(description = "状态: 1=上架, 0=下架")
        private Integer status;
    }
}
