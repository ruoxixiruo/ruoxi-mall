package com.ruoximall.module.order.converter;

import com.ruoximall.module.order.dto.OrderVO;
import com.ruoximall.module.order.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface OrderConverter {

    OrderConverter INSTANCE = Mappers.getMapper(OrderConverter.class);

    @Mapping(target = "statusText", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "userCouponId", ignore = true)
    @Mapping(target = "discountAmount", ignore = true)
    @Mapping(target = "payAmount", ignore = true)
    OrderVO toVO(Order order);
}
