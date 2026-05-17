package com.ruoximall.module.product.converter;

import com.ruoximall.module.product.dto.ProductVO;
import com.ruoximall.module.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ProductConverter {

    ProductConverter INSTANCE = Mappers.getMapper(ProductConverter.class);

    @Mapping(target = "categoryName", ignore = true)
    ProductVO toVO(Product product);
}
