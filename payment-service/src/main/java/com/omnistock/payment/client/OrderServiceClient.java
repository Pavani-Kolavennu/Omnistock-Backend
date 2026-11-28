package com.omnistock.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "order-service", configuration = PaymentFeignConfig.class)
public interface OrderServiceClient {

    @GetMapping("/orders/internal/{orderId}/payment-info")
    OrderPaymentInfo getPaymentInfo(@PathVariable int orderId);

    @PutMapping("/orders/internal/{orderId}/payment-status")
    void updatePaymentStatus(
            @PathVariable int orderId,
            @RequestParam String status);
}
