package com.omnistock.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "product-service",
        configuration = FeignConfig.class)
public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductData find(@PathVariable int id);

    public record ProductData(
            int id,
            String name,
            String description,
            int price,
            String category) {
    }
}