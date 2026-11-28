package com.omnistock.payment.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.omnistock.payment.dto.PaymentRequest;
import com.omnistock.payment.dto.PaymentResponse;
import com.omnistock.payment.enums.PaymentMethod;
import com.omnistock.payment.enums.PaymentStatus;
import com.omnistock.payment.exception.GlobalExceptionHandler;
import com.omnistock.payment.service.PaymentService;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PaymentController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createReturnsCreatedPaymentResponse() throws Exception {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken("alice", "token");
        PaymentResponse response = new PaymentResponse(
                7,
                42,
                "alice",
                new BigDecimal("125.00"),
                "txn-123",
                PaymentMethod.UPI,
                PaymentStatus.SUCCESS,
                LocalDateTime.parse("2026-01-01T10:00:00"));
        when(service.create(any(PaymentRequest.class), any(Authentication.class)))
                .thenReturn(response);

        mockMvc.perform(post("/payments")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                  "orderId": 42,
                                  "amount": 125.00,
                                  "paymentMethod": "UPI"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").value(7))
                .andExpect(jsonPath("$.transactionId").value("txn-123"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        verify(service).create(any(PaymentRequest.class), any(Authentication.class));
    }

    @Test
    void unsupportedPaymentMethodIsRejectedBeforeProcessing() throws Exception {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken("alice", "token");

        mockMvc.perform(post("/payments")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                  "orderId": 42,
                                  "amount": 125.00,
                                  "paymentMethod": "NET_BANKING"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(any(PaymentRequest.class), any(Authentication.class));
    }
}
