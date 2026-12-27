package com.spring.store.checkout;

import java.util.List;

import com.spring.store.items.Color;

// body of POST /checkout: the shopper's details plus everything in their cart
public record CheckoutRequest(
		String firstName,
		String lastName,
		String streetAddress,
		String email,
		String description, // optional note from the customer; may be null
		List<Line> lines) {

	// one cart row; the unit price is looked up server-side from itemLineId, never trusted from the client.
	// colors: one per colour layer of the item, bottom layer first (empty for items without a colour).
	// customText: the customer's description (custom items only). set/setText: items that offer sets only.
	public record Line(int itemLineId, int quantity, List<Color> colors,
			String customText, boolean set, String setText) {

		public Line(int itemLineId, int quantity, Color color) {
			this(itemLineId, quantity, color == null ? List.of() : List.of(color), null, false, null);
		}

	}

}
