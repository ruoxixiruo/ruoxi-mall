package com.ruoximall.module.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoximall.module.cart.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartMapper extends BaseMapper<CartItem> {
}
