package com.spring.store.discount;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// quantity discount, one of two kinds:
// - price rule (bApplyAll = false): when the combined quantity of all order lines sharing this
//   unit price reaches minQuantity, they all get discountPercent off
// - universal rule (bApplyAll = true): when the quantity of the whole order reaches minQuantity,
//   every line gets discountPercent off; price is unused (null).
//   While any active universal rule exists, price rules are switched off (see DiscountService).
@Entity
public class DiscountRule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// the unit price bucket this rule applies to; null for universal rules
	private Double price;

	// threshold; evaluated as combined quantity >= minQuantity
	private int minQuantity;

	// e.g. 10.0 means 10% off
	private double discountPercent;

	// inactive rules are skipped during calculation
	private boolean active = true;

	// true = universal rule: applies to all items, price ignored (column b_apply_all)
	private boolean bApplyAll = false;

	protected DiscountRule() {
		// required by JPA
	}

	public DiscountRule(Double price, int minQuantity, double discountPercent, boolean active) {
		this(price, minQuantity, discountPercent, active, false);
	}

	public DiscountRule(Double price, int minQuantity, double discountPercent, boolean active, boolean bApplyAll) {
		this.price = price;
		this.minQuantity = minQuantity;
		this.discountPercent = discountPercent;
		this.active = active;
		this.bApplyAll = bApplyAll;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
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

	// "applyAll" in JSON (the API and the front end)
	@JsonProperty("applyAll")
	public boolean isBApplyAll() {
		return bApplyAll;
	}

	@JsonProperty("applyAll")
	public void setBApplyAll(boolean bApplyAll) {
		this.bApplyAll = bApplyAll;
	}

}
