package com.ruoximall.module.cart.service;

import com.ruoximall.module.cart.dto.CartVO;

import java.util.List;

public interface CartService {

    void add(Long userId, Long productId, Long skuId, Integer quantity);

    List<CartVO> list(Long userId);

    void updateQuantity(Long userId, Long cartId, Integer quantity);

    void toggleSelect(Long userId, Long cartId);

    void remove(Long userId, Long cartId);
}
