package com.omnistock.payment.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.omnistock.payment.client.OrderPaymentInfo;
import com.omnistock.payment.client.OrderServiceClient;
import com.omnistock.payment.dto.PaymentRequest;
import com.omnistock.payment.dto.PaymentResponse;
import com.omnistock.payment.entity.Payment;
import com.omnistock.payment.enums.PaymentMethod;
import com.omnistock.payment.enums.PaymentStatus;
import com.omnistock.payment.repository.PaymentRepository;

import feign.FeignException;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final OrderServiceClient orderServiceClient;

    public PaymentService(
            PaymentRepository repository,
            OrderServiceClient orderServiceClient) {
        this.repository = repository;
        this.orderServiceClient = orderServiceClient;
    }

    public PaymentResponse create(PaymentRequest request, Authentication authentication) {
        OrderPaymentInfo order = getOrder(request.getOrderId());
        String customerId = authentication.getName();
        ensureOrderAccess(order, customerId, isManager(authentication));

        BigDecimal orderAmount = BigDecimal.valueOf(order.totalPrice());
        if (request.getAmount().compareTo(orderAmount) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount must match the order total");
        }
        if (request.getPaymentMethod() != PaymentMethod.UPI
                && request.getPaymentMethod() != PaymentMethod.CARD) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment method must be UPI or CARD");
        }

        var existingSuccessfulPayment = repository.findBySuccessfulOrderId(order.id());
        if (existingSuccessfulPayment.isPresent()) {
            if (existingSuccessfulPayment.get().getStatus() == PaymentStatus.SUCCESS) {
                updateOrderStatus(order.id(), "PAID");
            } else if (existingSuccessfulPayment.get().getStatus() == PaymentStatus.REFUNDED) {
                updateOrderStatus(order.id(), "REFUNDED");
            }
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This order already has a successful payment");
        }
        if (!order.status().equals("PENDING_PAYMENT")
                && !order.status().equals("PAYMENT_FAILED")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is not available for payment");
        }

        Payment payment = new Payment(
                order.id(),
                order.customerUsername(),
                orderAmount,
                request.getPaymentMethod());
        payment.complete(PaymentStatus.SUCCESS);

        Payment saved = repository.save(payment);
        updateOrderStatus(order.id(), "PAID");
        return new PaymentResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(long paymentId, Authentication authentication) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));
        ensurePaymentAccess(payment, authentication);
        return new PaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByOrderId(int orderId, Authentication authentication) {
        Payment payment = repository.findFirstByOrderIdOrderByCreatedAtDesc(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found for order"));
        ensurePaymentAccess(payment, authentication);
        return new PaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerHistory(
            String customerId,
            Authentication authentication) {
        if (!isManager(authentication) && !customerId.equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer history not found");
        }
        return repository.findAllByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(PaymentResponse::new)
                .toList();
    }

    @Transactional
    public PaymentResponse refund(long paymentId, Authentication authentication) {

        if (!isManager(authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only managers can refund payments");
        }

        Payment payment = repository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            updateOrderStatus(payment.getOrderId(), "REFUNDED");
            return new PaymentResponse(payment);
        }

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only successful payments can be refunded");
        }

        payment.refund();
        Payment saved = repository.save(payment);

        updateOrderStatus(saved.getOrderId(), "REFUNDED");

        return new PaymentResponse(saved);
    }
    
    private OrderPaymentInfo getOrder(int orderId) {
        try {
            return orderServiceClient.getPaymentInfo(orderId);

        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found", exception);

        } catch (FeignException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Order service is unavailable",
                    exception);
        }
    }
    
    private void updateOrderStatus(int orderId, String status) {
        try {
            orderServiceClient.updatePaymentStatus(orderId, status);
        } catch (FeignException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not update order payment status",
                    exception);
        }
    }

    private void ensureOrderAccess(
            OrderPaymentInfo order,
            String customerId,
            boolean manager) {
        if (!manager && !order.customerUsername().equals(customerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
    }

    private void ensurePaymentAccess(Payment payment, Authentication authentication) {
        if (!isManager(authentication)
                && !payment.getCustomerId().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        }
    }

    private boolean isManager(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER"));
    }
}
