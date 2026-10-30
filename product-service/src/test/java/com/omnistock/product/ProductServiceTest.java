package com.omnistock.product;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;
    @InjectMocks
    private ProductService service;

    @Test
    void findAllDelegatesToRepository() {
        List<Product> products = List.of(new Product("Keyboard", "USB", 50, "Accessories"));
        when(repository.findAll()).thenReturn(products);

        assertSame(products, service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsProduct() {
        Product product = new Product("Keyboard", "USB", 50, "Accessories");
        when(repository.findById(1)).thenReturn(Optional.of(product));

        assertSame(product, service.findById(1));
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.findById(1));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateChangesProductAndSavesIt() {
        Product product = new Product("Old", "Old description", 10, "Old category");
        ProductRequest request = mock(ProductRequest.class);
        when(repository.findById(1)).thenReturn(Optional.of(product));
        when(request.getName()).thenReturn("New");
        when(request.getDescription()).thenReturn("New description");
        when(request.getPrice()).thenReturn(20);
        when(request.getCategory()).thenReturn("New category");
        when(repository.save(product)).thenReturn(product);

        assertSame(product, service.update(1, request));
        assertEquals("New", product.getName());
        assertEquals(20, product.getPrice());
        verify(repository).save(product);
    }

    @Test
    void deleteFindsAndDeletesProduct() {
        Product product = new Product("Keyboard", "USB", 50, "Accessories");
        when(repository.findById(1)).thenReturn(Optional.of(product));

        service.delete(1);

        verify(repository).delete(product);
    }

    @Test
    void createBuildsAndSavesProductFromRequest() {
        ProductRequest request = mock(ProductRequest.class);
        when(request.getName()).thenReturn("Mouse");
        when(request.getDescription()).thenReturn("Wireless");
        when(request.getPrice()).thenReturn(30);
        when(request.getCategory()).thenReturn("Accessories");
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = service.create(request);

        assertEquals("Mouse", result.getName());
        assertEquals("Wireless", result.getDescription());
        assertEquals(30, result.getPrice());
        verify(repository).save(any(Product.class));
    }

    @Test
    void updateMissingProductThrowsAndDoesNotSave() {
        ProductRequest request = mock(ProductRequest.class);
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.update(99, request));

        verify(repository, never()).save(any());
    }

    @Test
    void deleteMissingProductThrowsAndDoesNotDelete() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.delete(99));

        verify(repository, never()).delete(any());
    }
}
