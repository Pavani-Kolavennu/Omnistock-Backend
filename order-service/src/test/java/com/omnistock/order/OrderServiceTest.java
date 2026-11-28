package com.omnistock.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.omnistock.order.client.InventoryClient;
import com.omnistock.order.client.ProductClient;
import com.omnistock.order.dto.OrderRequest;
import com.omnistock.order.dto.OrderResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;
    @Mock
    private ProductClient productClient;
    @Mock
    private InventoryClient inventoryClient;
    @Mock
    private Authentication authentication;
    @InjectMocks
    private OrderService service;

    @Test
    void placeReservesInventoryAndPersistsCalculatedTotal() {
        OrderRequest request = mock(OrderRequest.class);
        when(request.getProductId()).thenReturn(3);
        when(request.getWarehouse()).thenReturn("WH-A");
        when(request.getQuantity()).thenReturn(4);
        when(authentication.getName()).thenReturn("alice");
        when(productClient.find(3)).thenReturn(
                new ProductClient.ProductData(3, "Keyboard", "USB", 25, "Accessories"));
        when(repository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = service.place(request, authentication);

        assertEquals(3, response.getProductId());
        assertEquals(100, response.getTotalPrice());
        assertEquals("PENDING_PAYMENT", response.getStatus());
        verify(inventoryClient).reserve(3, "WH-A", 4);
        verify(repository).save(any(Order.class));
    }

    @Test
    void findAllDelegatesToRepository() {
        when(repository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.findAll().isEmpty());
        verify(repository).findAll();
    }

    @Test
    void productClientFailurePreventsReservationAndSave() {
        OrderRequest request = mock(OrderRequest.class);
        when(request.getProductId()).thenReturn(3);
        when(productClient.find(3)).thenThrow(new IllegalStateException("product unavailable"));

        assertThrows(IllegalStateException.class, () -> service.place(request, authentication));

        verifyNoInteractions(inventoryClient);
        verify(repository, never()).save(any());
    }

    @Test
    void inventoryClientFailurePreventsOrderSave() {
        OrderRequest request = mock(OrderRequest.class);
        when(request.getProductId()).thenReturn(3);
        when(request.getWarehouse()).thenReturn("WH-A");
        when(request.getQuantity()).thenReturn(4);
        when(productClient.find(3)).thenReturn(
                new ProductClient.ProductData(3, "Keyboard", "USB", 25, "Accessories"));
        doThrow(new IllegalStateException("inventory unavailable"))
                .when(inventoryClient).reserve(3, "WH-A", 4);

        assertThrows(IllegalStateException.class, () -> service.place(request, authentication));

        verify(repository, never()).save(any());
    }

    @Test
    void placePassesProductWarehouseAndQuantityToInventoryClient() {
        OrderRequest request = mock(OrderRequest.class);
        when(request.getProductId()).thenReturn(8);
        when(request.getWarehouse()).thenReturn("WH-B");
        when(request.getQuantity()).thenReturn(2);
        when(authentication.getName()).thenReturn("bob");
        when(productClient.find(8)).thenReturn(
                new ProductClient.ProductData(8, "Monitor", "4K", 200, "Displays"));
        when(repository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.place(request, authentication);

        verify(inventoryClient).reserve(8, "WH-B", 2);
    }

    @Test
    void paymentStatusCanConfirmAPendingOrder() {
        Order order = new Order(3, "WH-A", 2, "alice", 50);
        when(repository.findById(10)).thenReturn(java.util.Optional.of(order));
        when(repository.save(order)).thenReturn(order);

        service.updatePaymentStatus(10, "PAID");

        assertEquals("PAID", order.getStatus());
        verify(repository).save(order);
    }

    @Test
    void pendingOrderCannotBeMarkedRefunded() {
        Order order = new Order(3, "WH-A", 2, "alice", 50);
        when(repository.findById(10)).thenReturn(java.util.Optional.of(order));

        assertThrows(
                ResponseStatusException.class,
                () -> service.updatePaymentStatus(10, "REFUNDED"));

        verify(repository, never()).save(order);
    }
}
