
package com.omnistock.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.omnistock.payment.client.OrderPaymentInfo;
import com.omnistock.payment.client.OrderServiceClient;
import com.omnistock.payment.dto.PaymentRequest;
import com.omnistock.payment.dto.PaymentResponse;
import com.omnistock.payment.entity.Payment;
import com.omnistock.payment.enums.PaymentMethod;
import com.omnistock.payment.enums.PaymentStatus;
import com.omnistock.payment.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @Mock
    private OrderServiceClient orderServiceClient;

    @InjectMocks
    private PaymentService service;

    private Authentication customer;
    private Authentication manager;

    @BeforeEach
    void setUp() {
        customer = new UsernamePasswordAuthenticationToken(
                "alice",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        manager = new UsernamePasswordAuthenticationToken(
                "manager",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));
    }

    @Test
    void successfulPaymentUpdatesOrderAndStoresSuccessfulOrderKey() {
        when(orderServiceClient.getPaymentInfo(42))
                .thenReturn(new OrderPaymentInfo(42, "alice", 125, "PENDING_PAYMENT"));
        when(repository.findBySuccessfulOrderId(42)).thenReturn(Optional.empty());
        when(repository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = service.create(request(), customer);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("alice", response.getCustomerId());

        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                payment -> Integer.valueOf(42).equals(payment.getSuccessfulOrderId())));

        verify(orderServiceClient).updatePaymentStatus(42, "PAID");
    }

    @Test
    void cardPaymentIsAutomaticallyMarkedSuccessful() {
        when(orderServiceClient.getPaymentInfo(42))
                .thenReturn(new OrderPaymentInfo(42, "alice", 125, "PENDING_PAYMENT"));
        when(repository.findBySuccessfulOrderId(42)).thenReturn(Optional.empty());
        when(repository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentRequest request = request();
        request.setPaymentMethod(PaymentMethod.CARD);
        PaymentResponse response = service.create(request, customer);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        verify(orderServiceClient).updatePaymentStatus(42, "PAID");
    }

    @Test
    void amountMustMatchTheOrderTotal() {
        when(orderServiceClient.getPaymentInfo(42))
                .thenReturn(new OrderPaymentInfo(42, "alice", 125, "PENDING_PAYMENT"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(requestWithAmount(
                        new BigDecimal("124.99")), customer));

        assertEquals(400, exception.getStatusCode().value());

        verify(repository, never()).save(any());
        verify(orderServiceClient, never()).updatePaymentStatus(any(Integer.class), any());
    }

    @Test
    void missingPaymentMethodDoesNotCreatePaymentOrUpdateOrder() {
        when(orderServiceClient.getPaymentInfo(42))
                .thenReturn(new OrderPaymentInfo(42, "alice", 125, "PENDING_PAYMENT"));
        PaymentRequest request = request();
        request.setPaymentMethod(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(request, customer));

        assertEquals(400, exception.getStatusCode().value());
        verify(repository, never()).save(any());
        verify(orderServiceClient, never()).updatePaymentStatus(any(Integer.class), any());
    }

    @Test
    void customerCannotPayAnotherCustomersOrder() {
        when(orderServiceClient.getPaymentInfo(42))
                .thenReturn(new OrderPaymentInfo(42, "bob", 125, "PENDING_PAYMENT"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(request(), customer));

        assertEquals(404, exception.getStatusCode().value());

        verify(repository, never()).save(any());
    }

    @Test
    void successfulPaymentForOrderCannotBeDuplicated() {
        Payment existing = new Payment(
                42, "alice", new BigDecimal("125.00"), PaymentMethod.UPI);
        existing.complete(PaymentStatus.SUCCESS);

        when(orderServiceClient.getPaymentInfo(42))
                .thenReturn(new OrderPaymentInfo(42, "alice", 125, "PAID"));
        when(repository.findBySuccessfulOrderId(42))
                .thenReturn(Optional.of(existing));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(request(), customer));

        assertEquals(409, exception.getStatusCode().value());

        verify(orderServiceClient).updatePaymentStatus(42, "PAID");
        verify(repository, never()).save(any());
    }

    @Test
    void refundCanBeRepeatedWithoutChangingTheRefundedState() {
        Payment payment = new Payment(
                42, "alice", new BigDecimal("125.00"), PaymentMethod.CARD);
        payment.complete(PaymentStatus.SUCCESS);
        payment.refund();

        when(repository.findByIdForUpdate(9L))
                .thenReturn(Optional.of(payment));

        PaymentResponse response = service.refund(9L, manager);

        assertEquals(PaymentStatus.REFUNDED, response.getStatus());

        verify(orderServiceClient).updatePaymentStatus(42, "REFUNDED");
        verify(repository, never()).save(any());
    }

    @Test
    void successfulPaymentCanBeRefundedAndUpdatesOrder() {
        Payment payment = new Payment(
                42, "alice", new BigDecimal("125.00"), PaymentMethod.CARD);
        payment.complete(PaymentStatus.SUCCESS);

        when(repository.findByIdForUpdate(9L))
                .thenReturn(Optional.of(payment));
        when(repository.save(payment)).thenReturn(payment);

        PaymentResponse response = service.refund(9L, manager);

        assertEquals(PaymentStatus.REFUNDED, response.getStatus());

        verify(orderServiceClient).updatePaymentStatus(42, "REFUNDED");
        verify(repository).save(payment);
    }

    private PaymentRequest request() {
        return requestWithAmount(new BigDecimal("125.00"));
    }

    private PaymentRequest requestWithAmount(BigDecimal amount) {
        PaymentRequest request = new PaymentRequest();
        request.setOrderId(42);
        request.setAmount(amount);
        request.setPaymentMethod(PaymentMethod.UPI);

        return request;
    }
}
