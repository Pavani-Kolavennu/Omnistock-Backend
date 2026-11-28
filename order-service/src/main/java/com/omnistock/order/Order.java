package com.omnistock.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private int productId;
	private String warehouse;
	private int quantity;
	private String customerUsername;
	private int totalPrice;
	private String status;
	private LocalDateTime createdAt;

	public Order() 
	{ 
		
	}
	public Order(int productId, String warehouse, int quantity, String customerUsername, int totalPrice) 
	{
		this.productId = productId; 
		this.warehouse = warehouse; 
		this.quantity = quantity;
		this.customerUsername = customerUsername; 
		this.totalPrice = totalPrice; 
		this.status = "PENDING_PAYMENT"; 
		this.createdAt = LocalDateTime.now();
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
	public String getCustomerUsername() 
	{ 
		return customerUsername; 
	}
	public int getTotalPrice() 
	{ 
		return totalPrice; 
	}
	public String getStatus() 
	{ 
		return status; 
	}
	void setStatus(String status) 
	{ 
		this.status = status; 
	}
	public LocalDateTime getCreatedAt() 
	{ 
		return createdAt; 
	}

}
