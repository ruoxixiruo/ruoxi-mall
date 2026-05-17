package com.ruoximall.module.order.service;

import com.ruoximall.common.PageResult;
import com.ruoximall.module.order.dto.OrderVO;

public interface OrderService {

    OrderVO create(Long userId, Long userCouponId, Long addressId);

    PageResult<OrderVO> list(Long userId, Integer page, Integer size, Integer status);

    OrderVO detail(Long userId, Long orderId);

    void pay(Long userId, Long orderId);

    void ship(Long orderId);

    void complete(Long userId, Long orderId);

    void cancel(Long userId, Long orderId);

    void deleteCancelled(Long userId, Long orderId);
}
