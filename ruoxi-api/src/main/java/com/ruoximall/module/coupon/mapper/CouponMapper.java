package com.ruoximall.module.coupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoximall.module.coupon.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    @Update("UPDATE t_coupon SET used_qty = used_qty + 1 WHERE id = #{id}")
    int incrementUsedQty(@Param("id") Long id);
}
