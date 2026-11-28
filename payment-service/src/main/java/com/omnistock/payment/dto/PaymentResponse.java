package com.omnistock.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.omnistock.payment.entity.Payment;
import com.omnistock.payment.enums.PaymentMethod;
import com.omnistock.payment.enums.PaymentStatus;

public class PaymentResponse {

    private final long paymentId;
    private final int orderId;
    private final String customerId;
    private final BigDecimal amount;
    private final String transactionId;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus status;
    private final LocalDateTime createdAt;

    public PaymentResponse(Payment payment) {
        this(
                payment.getId(),
                payment.getOrderId(),
                payment.getCustomerId(),
                payment.getAmount(),
                payment.getTransactionId(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getCreatedAt());
    }

    public PaymentResponse(
            long paymentId,
            int orderId,
            String customerId,
            BigDecimal amount,
            String transactionId,
            PaymentMethod paymentMethod,
            PaymentStatus status,
            LocalDateTime createdAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;
        this.transactionId = transactionId;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getPaymentId() {
        return paymentId;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
