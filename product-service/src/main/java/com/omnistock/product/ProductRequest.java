package com.omnistock.product;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public class ProductRequest {
	@NotBlank 
	private String name;
	private String description;
	@NotNull 
	private int price;
	@NotBlank 
	private String category;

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

}
