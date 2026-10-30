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
        assertEquals("CONFIRMED", response.getStatus());
        verify(inventoryClient).reserve(3, "WH-A", 4);
        verify(repository).save(any(Order.class));
    }

    @Test
    void findAllDelegatesToRepository() {
        when(repository.findAll()).thenReturn(java.util.List.of());

        assertTrue(service.findAll().isEmpty());
        verify(repository).findAll();
    }
}
