package com.omnistock.product;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private String name;
	private String description;
	private int price;
	private String category;

	public Product() 
	{ 
		
	}

	public Product(String name, String description, int price, String category) 
	{
		this.name = name;
		this.description = description;
		this.price = price;
		this.category = category;
	}

	public int getId() 
	{ 
		return id; 
	}
	public String getName() 
	{ 
		return name; 
	}
	public String getDescription() 
	{ 
		return description; 
	}
	public int getPrice()
	{ 
		return price; 
	}
	public String getCategory() 
	{ 
		return category; 
	}
	public void update(String name, String description, int price, String category) {
		this.name = name;
		this.description = description;
		this.price = price;
		this.category = category;
	}

}
