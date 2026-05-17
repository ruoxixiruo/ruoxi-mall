package com.ruoximall.module.payment.controller;

import com.ruoximall.common.Result;
import com.ruoximall.module.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "支付模块", description = "模拟支付")
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "模拟支付")
    @PostMapping("/pay/{orderId}")
    public Result<?> pay(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        paymentService.pay(orderId);
        return Result.success();
    }
}
