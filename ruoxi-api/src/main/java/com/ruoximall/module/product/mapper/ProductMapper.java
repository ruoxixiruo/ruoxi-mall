package com.ruoximall.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoximall.module.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Update("UPDATE t_product SET stock = stock - #{delta} WHERE id = #{id}")
    int deductStock(@Param("id") Long id, @Param("delta") int delta);
}
