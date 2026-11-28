package com.omnistock.order.dto;

public record OrderPaymentDetails(
        int id,
        String customerUsername,
        int totalPrice,
        String status) {
}
