package com.omnistock.inventory;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) 
    {
        this.service = service;
    }

    @GetMapping("/view")
    public ResponseEntity<List<Inventory>> all() 
    {
        return ResponseEntity.ok(service.findAll());
    }

    @PostMapping("/save")
    public ResponseEntity<Inventory> create(
            @Valid @RequestBody StockUpdateRequest request) {

        Inventory inventory = service.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(inventory);
    }

    @PutMapping("/{productId}/reserve")
    public ResponseEntity<Inventory> reserve(
            @PathVariable int productId,
            @RequestParam String warehouse,
            @RequestParam int quantity) {

        Inventory inventory = service.reserve(
                productId,
                warehouse,
                quantity
        );

        return ResponseEntity.ok(inventory);
    }
}