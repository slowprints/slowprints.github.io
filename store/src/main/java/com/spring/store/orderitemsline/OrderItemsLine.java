package com.spring.store.orderitemsline;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.spring.store.items.Color;
import com.spring.store.items.Font;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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

	// one colour per layer, bottom layer first; empty for items without a colour (column colors, e.g. "BLACK,GREEN")
	@Convert(converter = ColorListConverter.class)
	private List<Color> colors = new ArrayList<>();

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

	public OrderItemsLine(int orderId, int itemLineId, int quantity, List<Color> colors,
			String customText, Font customFont) {
		this(orderId, itemLineId, quantity, colors, customText, customFont, false, null);
	}

	public OrderItemsLine(int orderId, int itemLineId, int quantity, List<Color> colors,
			String customText, Font customFont, boolean bSet, String setText) {
		this.orderId = orderId;
		this.itemLineId = itemLineId;
		this.quantity = quantity;
		this.colors = colors == null ? new ArrayList<>() : new ArrayList<>(colors);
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

	public List<Color> getColors() {
		return colors;
	}

	public void setColors(List<Color> colors) {
		this.colors = colors == null ? new ArrayList<>() : new ArrayList<>(colors);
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
