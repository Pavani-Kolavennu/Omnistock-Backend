package com.omnistock.inventory;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) 
    {
        this.repository = repository;
    }

    public List<Inventory> findAll() 
    {
        return repository.findAll();
    }

    public Inventory create(StockUpdateRequest request) 
    {

        return repository
                .findByProductIdAndWarehouse(
                        request.getProductId(),
                        request.getWarehouse()
                )
                .map(existing -> {
                    existing.add(request.getQuantity());
                    return repository.save(existing);
                })
                .orElseGet(() ->
                        repository.save(
                                new Inventory(
                                        request.getProductId(),
                                        request.getWarehouse(),
                                        request.getQuantity(),
                                        request.getLowStockThreshold()
                                )
                        )
                );
    }

    @Transactional
    public Inventory reserve(
            int productId,
            String warehouse,
            int quantity) {

        Inventory item = repository
                .findByProductIdAndWarehouse(productId, warehouse)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Inventory not found"
                        )
                );

        if (!item.reserve(quantity)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock"
            );
        }

        return repository.save(item);
    }
}