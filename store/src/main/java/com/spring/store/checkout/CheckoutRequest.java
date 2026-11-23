package com.spring.store.checkout;

import java.util.List;

import com.spring.store.items.Color;

// body of POST /checkout: the shopper's details plus everything in their cart
public record CheckoutRequest(
		String firstName,
		String lastName,
		String streetAddress,
		String email,
		List<Line> lines) {

	// one cart row; the unit price is looked up server-side from itemLineId, never trusted from the client
	public record Line(int itemLineId, int quantity, Color color) {
	}

}
