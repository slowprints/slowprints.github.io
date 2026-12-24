package com.spring.store.orderitemsline;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.spring.store.items.Color;
import com.spring.store.items.Font;

import jakarta.persistence.Column;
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

	// the only colour, or the base (bottom layer) colour of a dual-colour item
	@Enumerated(EnumType.STRING)
	private Color color;

	// second colour of a dual-colour item (top layer); null for single-colour items
	@Enumerated(EnumType.STRING)
	private Color topColor;

	// personalization for custom items; both nullable (only allowed when the item is custom).
	// customText is the customer's description of what they want made
	@Column(length = 500)
	private String customText;

	@Enumerated(EnumType.STRING)
	private Font customFont;

	// ordered as a set (only for items with bHasSet), and what the set should include
	private boolean bSet = false;

	@Column(length = 500)
	private String setText;

	protected OrderItemsLine() {
		// required by JPA
	}

	public OrderItemsLine(int orderId, int itemLineId, int quantity, Color color,
			String customText, Font customFont) {
		this(orderId, itemLineId, quantity, color, null, customText, customFont, false, null);
	}

	public OrderItemsLine(int orderId, int itemLineId, int quantity, Color color, Color topColor,
			String customText, Font customFont, boolean bSet, String setText) {
		this.orderId = orderId;
		this.itemLineId = itemLineId;
		this.quantity = quantity;
		this.color = color;
		this.topColor = topColor;
		this.customText = customText;
		this.customFont = customFont;
		this.bSet = bSet;
		this.setText = setText;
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

	public Color getTopColor() {
		return topColor;
	}

	public void setTopColor(Color topColor) {
		this.topColor = topColor;
	}

	@JsonProperty("set")
	public boolean isBSet() {
		return bSet;
	}

	@JsonProperty("set")
	public void setBSet(boolean bSet) {
		this.bSet = bSet;
	}

	public String getSetText() {
		return setText;
	}

	public void setSetText(String setText) {
		this.setText = setText;
	}

}
