package com.omnistock.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory")
public class Inventory {
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private int productId;
	private String warehouse;
	private int quantity;
	private int lowStockThreshold;

	public Inventory() { }
	public Inventory(int productId, String warehouse, int quantity, int lowStockThreshold) 
	{
		this.productId = productId; 
		this.warehouse = warehouse; 
		this.quantity = quantity; 
		this.lowStockThreshold = lowStockThreshold;
	}
	public int getId() 
	{ 
		return id; 
	}
	public int getProductId() 
	{ 
		return productId; 
	}
	public String getWarehouse() 
	{ 
		return warehouse; 
	}
	public int getQuantity() 
	{ 
		return quantity;
	}
	public int getLowStockThreshold() 
	{ 
		return lowStockThreshold; 
	}
	public boolean isLowStock() 
	{ 
		return quantity <= lowStockThreshold; 
	}
	public void add(int amount) 
	{ 
		quantity += amount; 
	}
	public boolean reserve(int amount) 
	{ 
		if (amount > quantity) {
			return false; 
		}
		quantity -= amount; 
		return true; 
	}

}
