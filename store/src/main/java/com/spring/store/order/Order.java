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

	// who placed the order (soft reference to Customer.customerId)
	private int customerId;

	// where this order is delivered (kept per order, so past orders keep the address they shipped to)
	private String streetAddress;

	private boolean bProcessed = false;

	// optional note the customer wrote at checkout; null if none
	@Column(length = 1000)
	private String description;

	protected Order() {
		// required by JPA
	}

	public Order(int customerId, String streetAddress, boolean bProcessed) {
		this.customerId = customerId;
		this.streetAddress = streetAddress;
		this.bProcessed = bProcessed;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getStreetAddress() {
		return streetAddress;
	}

	public void setStreetAddress(String streetAddress) {
		this.streetAddress = streetAddress;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isBProcessed() {
		return bProcessed;
	}

	public void setBProcessed(boolean bProcessed) {
		this.bProcessed = bProcessed;
	}

}
