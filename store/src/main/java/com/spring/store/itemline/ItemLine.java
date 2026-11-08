package com.spring.store.itemline;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ItemLine {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer itemLineId;

	// parent Item id (soft reference to Item.id)
	private int itemId;

	private double length;

	private double width;

	// nullable: some items are flat and have no height
	private Double height;

	private int size;

	private double price;

	protected ItemLine() {
		// required by JPA
	}

	public ItemLine(int itemId, double length, double width, Double height, int size, double price) {
		this.itemId = itemId;
		this.length = length;
		this.width = width;
		this.height = height;
		this.size = size;
		this.price = price;
	}

	public Integer getItemLineId() {
		return itemLineId;
	}

	public void setItemLineId(Integer itemLineId) {
		this.itemLineId = itemLineId;
	}

	public int getItemId() {
		return itemId;
	}

	public void setItemId(int itemId) {
		this.itemId = itemId;
	}

	public double getLength() {
		return length;
	}

	public void setLength(double length) {
		this.length = length;
	}

	public double getWidth() {
		return width;
	}

	public void setWidth(double width) {
		this.width = width;
	}

	public Double getHeight() {
		return height;
	}

	public void setHeight(Double height) {
		this.height = height;
	}

	public int getSize() {
		return size;
	}

	public void setSize(int size) {
		this.size = size;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

}
