package com.omnistock.auth;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(unique = true, nullable = false)
	private String username;
	private String password;
	private String role;
	public User() { }
	public User(String username, String password, String role) 
	{ 
		this.username = username; 
		this.password = password; 
		this.role = role; 
	}
	public String getUsername() 
	{ 
		return username; 
	}
	public String getPassword() 
	{ 
		return password; 
	}
	public String getRole() 
	{ 
		return role; 
	}

}
