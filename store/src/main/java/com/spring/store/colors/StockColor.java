package com.spring.store.colors;

import com.spring.store.items.Color;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// a color in stock, offered for every item (table "colors")
@Entity
@Table(name = "colors")
public class StockColor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer colorId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, unique = true)
	private Color color;

	// false = out of stock: hidden on the site and refused at checkout
	@Column(name = "is_available", nullable = false)
	private boolean available = true;

	protected StockColor() {
		// required by JPA
	}

	public StockColor(Color color, boolean available) {
		this.color = color;
		this.available = available;
	}

	public Integer getColorId() {
		return colorId;
	}

	public void setColorId(Integer colorId) {
		this.colorId = colorId;
	}

	public Color getColor() {
		return color;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

}
