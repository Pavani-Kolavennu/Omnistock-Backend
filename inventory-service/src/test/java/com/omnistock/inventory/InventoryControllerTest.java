package com.omnistock.inventory;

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
class InventoryControllerTest {

    @Mock
    private InventoryService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new InventoryController(service)).build();
    }

    @Test
    void viewReturnsInventory() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Inventory(7, "WH-A", 10, 2)));

        mockMvc.perform(get("/inventory/view"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(7))
                .andExpect(jsonPath("$[0].quantity").value(10));
    }

    @Test
    void reserveReturnsUpdatedInventory() throws Exception {
        when(service.reserve(7, "WH-A", 3)).thenReturn(new Inventory(7, "WH-A", 7, 2));

        mockMvc.perform(put("/inventory/7/reserve")
                        .param("warehouse", "WH-A")
                        .param("quantity", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(7));

        verify(service).reserve(7, "WH-A", 3);
    }

    @Test
    void saveReturnsCreatedInventory() throws Exception {
        when(service.create(any(StockUpdateRequest.class)))
                .thenReturn(new Inventory(7, "WH-A", 10, 2));

        mockMvc.perform(post("/inventory/save")
                        .contentType("application/json")
                        .content("{\"productId\":7,\"warehouse\":\"WH-A\",\"quantity\":10,\"lowStockThreshold\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(7));
    }

    @Test
    void saveRejectsBlankWarehouse() throws Exception {
        mockMvc.perform(post("/inventory/save")
                        .contentType("application/json")
                        .content("{\"productId\":7,\"warehouse\":\"\",\"quantity\":10}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void reserveRequiresWarehouseAndQuantityParameters() throws Exception {
        mockMvc.perform(put("/inventory/7/reserve")
                        .param("warehouse", "WH-A"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
