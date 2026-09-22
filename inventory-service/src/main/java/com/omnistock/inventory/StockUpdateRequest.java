package com.omnistock.inventory;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public class StockUpdateRequest {
	@NotNull 
	private int productId;
	@NotBlank 
	private String warehouse;
	private int quantity;
	private int lowStockThreshold = 10;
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

}
