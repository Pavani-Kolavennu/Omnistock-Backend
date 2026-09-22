package com.omnistock.inventory;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {
	Optional<Inventory> findByProductIdAndWarehouse(int productId, String warehouse);
}
