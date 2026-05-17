package com.ruoximall.module.cart.converter;

import com.ruoximall.module.cart.dto.CartVO;
import com.ruoximall.module.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CartConverter {

    CartConverter INSTANCE = Mappers.getMapper(CartConverter.class);

    @Mapping(target = "id", source = "item.id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "skuId", source = "item.skuId")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "skuName", ignore = true)
    @Mapping(target = "productImage", source = "product.imageUrl")
    @Mapping(target = "price", ignore = true)
    @Mapping(target = "quantity", source = "item.quantity")
    @Mapping(target = "selected", source = "item.selected")
    @Mapping(target = "stock", ignore = true)
    CartVO toVO(com.ruoximall.module.cart.entity.CartItem item, Product product);
}
