package com.omnistock.product;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(service)).build();
    }

    @Test
    void viewReturnsProducts() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Product("Keyboard", "USB", 50, "Accessories")));

        mockMvc.perform(get("/products/view"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Keyboard"))
                .andExpect(jsonPath("$[0].price").value(50));
    }

    @Test
    void createReturnsCreatedProduct() throws Exception {
        Product product = new Product("Keyboard", "USB", 50, "Accessories");
        when(service.create(any(ProductRequest.class))).thenReturn(product);

        mockMvc.perform(post("/products/create")
                        .contentType("application/json")
                        .content("{\"name\":\"Keyboard\",\"description\":\"USB\",\"price\":50,\"category\":\"Accessories\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Keyboard"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/products/4"))
                .andExpect(status().isNoContent());

        verify(service).delete(4);
    }

    @Test
    void updateReturnsUpdatedProduct() throws Exception {
        when(service.update(eq(4), any(ProductRequest.class)))
                .thenReturn(new Product("Updated", "Updated description", 75, "Tools"));

        mockMvc.perform(put("/products/4")
                        .contentType("application/json")
                        .content("{\"name\":\"Updated\",\"description\":\"Updated description\",\"price\":75,\"category\":\"Tools\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.price").value(75));

        verify(service).update(eq(4), any(ProductRequest.class));
    }

    @Test
    void createRejectsBlankName() throws Exception {
        mockMvc.perform(post("/products/create")
                        .contentType("application/json")
                        .content("{\"name\":\"\",\"description\":\"USB\",\"price\":50,\"category\":\"Accessories\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
