package com.spring.store.discount;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// quantity discount keyed on a unit price: when the combined quantity of all
// order lines sharing this price reaches minQuantity, they all get discountPercent off
@Entity
public class DiscountRule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// the unit price bucket this rule applies to
	private double price;

	// threshold; evaluated as combined quantity >= minQuantity
	private int minQuantity;

	// e.g. 10.0 means 10% off
	private double discountPercent;

	// inactive rules are skipped during calculation
	private boolean active = true;

	protected DiscountRule() {
		// required by JPA
	}

	public DiscountRule(double price, int minQuantity, double discountPercent, boolean active) {
		this.price = price;
		this.minQuantity = minQuantity;
		this.discountPercent = discountPercent;
		this.active = active;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getMinQuantity() {
		return minQuantity;
	}

	public void setMinQuantity(int minQuantity) {
		this.minQuantity = minQuantity;
	}

	public double getDiscountPercent() {
		return discountPercent;
	}

	public void setDiscountPercent(double discountPercent) {
		this.discountPercent = discountPercent;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

}
