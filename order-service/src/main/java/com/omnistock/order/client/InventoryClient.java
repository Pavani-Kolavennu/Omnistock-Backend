package com.omnistock.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "inventory-service",
        configuration = FeignConfig.class)
public interface InventoryClient {

    @PutMapping("/inventory/{productId}/reserve")
    void reserve(
            @PathVariable int productId,
            @RequestParam String warehouse,
            @RequestParam int quantity);
}