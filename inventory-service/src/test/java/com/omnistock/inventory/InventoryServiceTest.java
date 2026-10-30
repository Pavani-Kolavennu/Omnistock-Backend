package com.omnistock.inventory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository repository;
    @InjectMocks
    private InventoryService service;

    @Test
    void createAddsQuantityToExistingInventory() {
        Inventory inventory = new Inventory(7, "WH-A", 5, 2);
        StockUpdateRequest request = mock(StockUpdateRequest.class);
        when(request.getProductId()).thenReturn(7);
        when(request.getWarehouse()).thenReturn("WH-A");
        when(request.getQuantity()).thenReturn(3);
        when(repository.findByProductIdAndWarehouse(7, "WH-A")).thenReturn(Optional.of(inventory));
        when(repository.save(inventory)).thenReturn(inventory);

        assertSame(inventory, service.create(request));
        assertEquals(8, inventory.getQuantity());
        verify(repository).save(inventory);
    }

    @Test
    void createSavesNewInventoryWhenNoneExists() {
        StockUpdateRequest request = mock(StockUpdateRequest.class);
        when(request.getProductId()).thenReturn(7);
        when(request.getWarehouse()).thenReturn("WH-A");
        when(request.getQuantity()).thenReturn(10);
        when(request.getLowStockThreshold()).thenReturn(3);
        when(repository.findByProductIdAndWarehouse(7, "WH-A")).thenReturn(Optional.empty());
        when(repository.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventory result = service.create(request);

        assertEquals(7, result.getProductId());
        assertEquals(10, result.getQuantity());
        assertEquals(3, result.getLowStockThreshold());
    }

    @Test
    void reserveReducesAvailableQuantity() {
        Inventory inventory = new Inventory(7, "WH-A", 10, 2);
        when(repository.findByProductIdAndWarehouse(7, "WH-A")).thenReturn(Optional.of(inventory));
        when(repository.save(inventory)).thenReturn(inventory);

        assertSame(inventory, service.reserve(7, "WH-A", 4));
        assertEquals(6, inventory.getQuantity());
    }

    @Test
    void reserveRejectsInsufficientStock() {
        Inventory inventory = new Inventory(7, "WH-A", 2, 1);
        when(repository.findByProductIdAndWarehouse(7, "WH-A")).thenReturn(Optional.of(inventory));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.reserve(7, "WH-A", 3));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void reserveRejectsMissingInventory() {
        when(repository.findByProductIdAndWarehouse(7, "WH-A")).thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.reserve(7, "WH-A", 1));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
