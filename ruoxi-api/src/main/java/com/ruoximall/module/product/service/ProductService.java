package com.ruoximall.module.product.service;

import com.ruoximall.common.PageResult;
import com.ruoximall.module.product.dto.CreateProductRequest;
import com.ruoximall.module.product.dto.ProductVO;

public interface ProductService {

    PageResult<ProductVO> list(Integer page, Integer size, Long categoryId, String keyword);

    PageResult<ProductVO> adminList(Integer page, Integer size, Long categoryId, String keyword);

    ProductVO detail(Long id);

    ProductVO createProduct(CreateProductRequest req);

    ProductVO updateProduct(Long id, CreateProductRequest req);

    void deleteProduct(Long id);
}
