package com.spring.store.items;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

@Entity
public class Item {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	// link to a photo or youtube video; may be null/empty
	private String media;

	private boolean custom = false;

	// shown on the item's page; null until one is written (up to 2000 characters)
	@Column(length = 2000)
	private String description;

	// true: the item page offers "order as a set" (column b_has_set)
	private boolean bHasSet = false;

	// true: the item is ordered in two colours, a base (bottom layer) and a top colour (column b_dual_colour)
	private boolean bDualColour = false;

	// true: colour doesn't apply; no colour picker, order lines are saved without a colour (column b_no_colour).
	// Takes priority over bDualColour
	private boolean bNoColour = false;

	// colors this item can be ordered in; stored in table item_color (item_id, color)
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "item_color", joinColumns = @JoinColumn(name = "item_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "color")
	private Set<Color> colors = new LinkedHashSet<>();

	protected Item() {
		// required by JPA
	}

	public Item(String name, String media, boolean custom) {
		this.name = name;
		this.media = media;
		this.custom = custom;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMedia() {
		return media;
	}

	public void setMedia(String media) {
		this.media = media;
	}

	public boolean isCustom() {
		return custom;
	}

	public void setCustom(boolean custom) {
		this.custom = custom;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@JsonProperty("hasSet")
	public boolean isBHasSet() {
		return bHasSet;
	}

	@JsonProperty("hasSet")
	public void setBHasSet(boolean bHasSet) {
		this.bHasSet = bHasSet;
	}

	@JsonProperty("dualColour")
	public boolean isBDualColour() {
		return bDualColour;
	}

	@JsonProperty("dualColour")
	public void setBDualColour(boolean bDualColour) {
		this.bDualColour = bDualColour;
	}

	@JsonProperty("noColour")
	public boolean isBNoColour() {
		return bNoColour;
	}

	@JsonProperty("noColour")
	public void setBNoColour(boolean bNoColour) {
		this.bNoColour = bNoColour;
	}

	public Set<Color> getColors() {
		return colors;
	}

	public void setColors(Set<Color> colors) {
		this.colors = colors;
	}

}
