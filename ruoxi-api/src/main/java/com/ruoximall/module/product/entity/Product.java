package com.ruoximall.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoximall.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product")
@Schema(description = "商品")
public class Product extends BaseEntity {

    @Schema(description = "商品ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属分类ID")
    private Long categoryId;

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

    @Schema(description = "规格属性名称(逗号分隔,如: 尺寸,颜色)")
    private String specNames;

    @Schema(description = "状态: 1=上架, 0=下架")
    private Integer status;
}
