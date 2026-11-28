package com.omnistock.order;

import com.omnistock.order.client.InventoryClient;
import com.omnistock.order.client.ProductClient;
import com.omnistock.order.dto.OrderRequest;
import com.omnistock.order.dto.OrderResponse;
import com.omnistock.order.dto.OrderPaymentDetails;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;

    public OrderService(
            OrderRepository repository,
            ProductClient productClient,
            InventoryClient inventoryClient) {

        this.repository = repository;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public OrderPaymentDetails paymentDetails(int orderId) {
        Order order = findOrder(orderId);
        return new OrderPaymentDetails(
                order.getId(),
                order.getCustomerUsername(),
                order.getTotalPrice(),
                order.getStatus());
    }

    public void updatePaymentStatus(int orderId, String status) {
        Order order = findOrder(orderId);
        String currentStatus = order.getStatus();

        if (currentStatus.equals(status)) {
            return;
        }

        boolean validTransition = switch (status) {
            case "PAID" -> currentStatus.equals("PENDING_PAYMENT")
                    || currentStatus.equals("PAYMENT_FAILED");
            case "PAYMENT_FAILED" -> currentStatus.equals("PENDING_PAYMENT");
            case "REFUNDED" -> currentStatus.equals("PAID");
            default -> false;
        };
        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid order payment status transition");
        }

        order.setStatus(status);
        repository.save(order);
    }

    private Order findOrder(int orderId) {
        return repository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));
    }

    public OrderResponse place(
            OrderRequest request,
            Authentication authentication) {

        String customerUsername =
                authentication.getName();

        var product =
                productClient.find(request.getProductId());

        inventoryClient.reserve(
                request.getProductId(),
                request.getWarehouse(),
                request.getQuantity()
        );

        int totalPrice =
                product.price() * request.getQuantity();

        Order saved = repository.save(
                new Order(
                        request.getProductId(),
                        request.getWarehouse(),
                        request.getQuantity(),
                        customerUsername,
                        totalPrice
                )
        );

        return new OrderResponse(
                saved.getId(),
                saved.getProductId(),
                saved.getWarehouse(),
                saved.getQuantity(),
                saved.getTotalPrice(),
                saved.getStatus(),
                saved.getCreatedAt()
        );
    }
}