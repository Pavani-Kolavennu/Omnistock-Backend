package com.omnistock.order.dto;

import java.time.LocalDateTime;
public class OrderResponse 
{
	private final int id;
	private final int productId;
	private final String warehouse;
	private final int quantity;
	private final int totalPrice;
	private final String status;
	private final LocalDateTime createdAt;
	public OrderResponse(int id, int productId, String warehouse, int quantity, int totalPrice, String status, LocalDateTime createdAt) 
	{
		this.id = id; 
		this.productId = productId; 
		this.warehouse = warehouse; 
		this.quantity = quantity; 
		this.totalPrice = totalPrice; 
		this.status = status; 
		this.createdAt = createdAt;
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
	public int getTotalPrice() 
	{ 
		return totalPrice; 
	}
	public String getStatus() 
	{ 
		return status; 
	}
	public LocalDateTime getCreatedAt() 
	{ 
		return createdAt; 
	}

}
