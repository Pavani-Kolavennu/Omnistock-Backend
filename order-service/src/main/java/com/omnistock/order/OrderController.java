package com.omnistock.order;

import com.omnistock.order.dto.OrderRequest;
import com.omnistock.order.dto.OrderResponse;
import com.omnistock.order.dto.OrderPaymentDetails;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/view")
    public ResponseEntity<List<Order>> all() {

        return ResponseEntity.ok(
                service.findAll());
    }

    @PostMapping("/create")
    public ResponseEntity<OrderResponse> place(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication) {

        OrderResponse order =
                service.place(request, authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(order);
    }

    @GetMapping("/internal/{orderId}/payment-info")
    public ResponseEntity<OrderPaymentDetails> paymentInfo(
            @PathVariable int orderId) {
        return ResponseEntity.ok(service.paymentDetails(orderId));
    }

    @PutMapping("/internal/{orderId}/payment-status")
    public ResponseEntity<Void> updatePaymentStatus(
            @PathVariable int orderId,
            @RequestParam String status) {
        service.updatePaymentStatus(orderId, status);
        return ResponseEntity.noContent().build();
    }
}