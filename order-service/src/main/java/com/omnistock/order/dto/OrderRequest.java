package com.omnistock.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class OrderRequest {

    @NotNull
    private int productId;

    @NotBlank
    private String warehouse;

    private int quantity;

    public int getProductId() {
        return productId;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public int getQuantity() {
        return quantity;
    }
}