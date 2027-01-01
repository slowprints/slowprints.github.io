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

	// true: the item page asks the customer to describe what they'd like (custom text)
	private boolean custom = false;

	// only for custom items: true = the description must be filled in, false = optional (column b_custom_required)
	private boolean bCustomRequired = false;

	// shown on the item's page; null until one is written (up to 2000 characters)
	@Column(length = 2000)
	private String description;

	// true: the item page offers "order as a set" (column b_has_set)
	private boolean bHasSet = false;

	public static final int MAX_COLOUR_LAYERS = 4;

	// how many colours the item is ordered in, bottom layer first (column colour_layers):
	// 0 = colour doesn't apply (no picker), 1 = one colour, 2 = base + top, ... up to MAX_COLOUR_LAYERS
	private int colourLayers = 1;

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

	@JsonProperty("customRequired")
	public boolean isBCustomRequired() {
		return bCustomRequired;
	}

	@JsonProperty("customRequired")
	public void setBCustomRequired(boolean bCustomRequired) {
		this.bCustomRequired = bCustomRequired;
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

	public int getColourLayers() {
		return colourLayers;
	}

	public void setColourLayers(int colourLayers) {
		if (colourLayers < 0 || colourLayers > MAX_COLOUR_LAYERS) {
			throw new IllegalArgumentException("colourLayers must be between 0 and " + MAX_COLOUR_LAYERS);
		}
		this.colourLayers = colourLayers;
	}

	public Set<Color> getColors() {
		return colors;
	}

	public void setColors(Set<Color> colors) {
		this.colors = colors;
	}

}
