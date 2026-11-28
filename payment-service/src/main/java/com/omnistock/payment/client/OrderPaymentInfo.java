package com.omnistock.payment.client;

public record OrderPaymentInfo(
        int id,
        String customerUsername,
        int totalPrice,
        String status) {
}
