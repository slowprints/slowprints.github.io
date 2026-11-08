package com.spring.store.orderitemsline;

import com.spring.store.items.Color;
import com.spring.store.items.Font;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class OrderItemsLine {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// parent Order id (soft reference to Order.id)
	private int orderId;

	// which ItemLine was ordered (soft reference to ItemLine.itemLineId)
	private int itemLineId;

	private int quantity;

	@Enumerated(EnumType.STRING)
	private Color color;

	// personalization for custom items; both nullable (only allowed when the item is custom)
	private String customText;

	@Enumerated(EnumType.STRING)
	private Font customFont;

	protected OrderItemsLine() {
		// required by JPA
	}

	public OrderItemsLine(int orderId, int itemLineId, int quantity, Color color,
			String customText, Font customFont) {
		this.orderId = orderId;
		this.itemLineId = itemLineId;
		this.quantity = quantity;
		this.color = color;
		this.customText = customText;
		this.customFont = customFont;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public int getItemLineId() {
		return itemLineId;
	}

	public void setItemLineId(int itemLineId) {
		this.itemLineId = itemLineId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public Color getColor() {
		return color;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public String getCustomText() {
		return customText;
	}

	public void setCustomText(String customText) {
		this.customText = customText;
	}

	public Font getCustomFont() {
		return customFont;
	}

	public void setCustomFont(Font customFont) {
		this.customFont = customFont;
	}

}
