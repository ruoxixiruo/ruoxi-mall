package com.ruoximall.module.product.service;

import com.ruoximall.module.product.dto.ProductVO;

import java.util.List;

public interface FavoriteService {

    void toggle(Long userId, Long productId);

    boolean isFavorited(Long userId, Long productId);

    List<ProductVO> list(Long userId);

    void remove(Long userId, Long productId);
}
