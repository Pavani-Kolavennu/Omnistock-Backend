package com.omnistock.order;

import com.omnistock.order.client.InventoryClient;
import com.omnistock.order.client.ProductClient;
import com.omnistock.order.dto.OrderRequest;
import com.omnistock.order.dto.OrderResponse;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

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