package com.spring.store.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders") // "order" is a reserved SQL keyword
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "username") // "user" is a reserved SQL keyword
	private String user;

	private String email;

	private boolean bProcessed = false;

	protected Order() {
		// required by JPA
	}

	public Order(String user, String email, boolean bProcessed) {
		this.user = user;
		this.email = email;
		this.bProcessed = bProcessed;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public boolean isBProcessed() {
		return bProcessed;
	}

	public void setBProcessed(boolean bProcessed) {
		this.bProcessed = bProcessed;
	}

}
