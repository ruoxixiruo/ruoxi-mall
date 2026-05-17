package com.ruoximall.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoximall.module.product.entity.ProductReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductReviewMapper extends BaseMapper<ProductReview> {

    @Update("UPDATE t_product_review SET likes_count = likes_count + 1 WHERE id = #{id}")
    int incrementLikes(@Param("id") Long id);

    @Update("UPDATE t_product_review SET likes_count = likes_count - 1 WHERE id = #{id} AND likes_count > 0")
    int decrementLikes(@Param("id") Long id);
}
