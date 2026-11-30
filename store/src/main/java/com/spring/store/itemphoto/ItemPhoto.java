package com.spring.store.itemphoto;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// one photo of an item; an item can have several, shown in sortOrder (0 = main photo on the item card)
@Entity
public class ItemPhoto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// parent Item id (soft reference to Item.id)
	private int itemId;

	// where the image lives: a path served by the front end (e.g. /photos/bookmark.jpg)
	// or, later, a full https:// URL from cloud storage
	private String url;

	// lowest first; the first photo is the item's main photo
	private int sortOrder;

	// short description for screen readers and when the image can't load
	private String altText;

	protected ItemPhoto() {
		// required by JPA
	}

	public ItemPhoto(int itemId, String url, int sortOrder, String altText) {
		this.itemId = itemId;
		this.url = url;
		this.sortOrder = sortOrder;
		this.altText = altText;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getItemId() {
		return itemId;
	}

	public void setItemId(int itemId) {
		this.itemId = itemId;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public int getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(int sortOrder) {
		this.sortOrder = sortOrder;
	}

	public String getAltText() {
		return altText;
	}

	public void setAltText(String altText) {
		this.altText = altText;
	}

}
