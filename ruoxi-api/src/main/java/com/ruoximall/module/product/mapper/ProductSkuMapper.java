package com.ruoximall.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoximall.module.product.entity.ProductSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSku> {

    @Update("UPDATE t_product_sku SET stock = stock - #{delta} WHERE id = #{id}")
    int deductStock(@Param("id") Long id, @Param("delta") int delta);
}
