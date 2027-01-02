package com.spring.store.order;

import java.math.BigDecimal;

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

	// delivery fee charged at checkout (app.delivery.*); 0 when delivery was free
	@Column(precision = 10, scale = 2)
	private BigDecimal deliveryFee = BigDecimal.ZERO;

	protected Order() {
		// required by JPA
	}

	public Order(int customerId, String streetAddress, boolean bProcessed) {
		this.customerId = customerId;
		this.streetAddress = streetAddress;
		this.bProcessed = bProcessed;
	}

	public BigDecimal getDeliveryFee() {
		return deliveryFee;
	}

	public void setDeliveryFee(BigDecimal deliveryFee) {
		this.deliveryFee = deliveryFee;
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
