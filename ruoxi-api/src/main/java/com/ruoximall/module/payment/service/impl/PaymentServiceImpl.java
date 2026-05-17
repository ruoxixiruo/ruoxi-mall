package com.ruoximall.module.payment.service.impl;

import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.module.order.entity.Order;
import com.ruoximall.module.order.mapper.OrderMapper;
import com.ruoximall.module.payment.entity.Payment;
import com.ruoximall.module.payment.mapper.PaymentMapper;
import com.ruoximall.module.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(400, "订单状态不允许支付");
        }

        // 模拟支付成功
        order.setStatus(1);
        orderMapper.updateById(order);

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(order.getTotalPrice());
        payment.setPayMethod("ONLINE");
        payment.setPayTime(LocalDateTime.now());
        paymentMapper.insert(payment);
    }
}
