package com.spring.store.orderview;

import java.math.BigDecimal;
import java.util.List;

import com.spring.store.items.Color;
import com.spring.store.items.Font;

// one order with its customer, every order item line, and totals (after quantity discounts, plus delivery)
public record OrderDetails(
		int orderId,
		boolean processed,
		Customer customer,
		String streetAddress,
		String description, // the customer's note from checkout; null if none
		List<Line> lines,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
		BigDecimal deliveryFee, // 0 when delivery was free
		BigDecimal grandTotal) {

	// null fields when the customer row no longer exists (soft reference)
	public record Customer(String firstName, String lastName, String email) {
	}

	public record Line(
			int orderItemsLineId,
			int itemLineId,
			Integer itemId, // null if the item line was deleted
			String itemName,
			Integer size,
			boolean multipleSizes, // true when the item comes in more than one size (show "Size N")
			int quantity,
			List<Color> colors, // one per colour layer, bottom layer first; empty for items without a colour
			String customText, // the customer's description of a custom item
			Font customFont,
			boolean set, // ordered as a set
			String setText, // what the set should include; may be null
			BigDecimal unitPrice,
			BigDecimal lineSubtotal,
			double discountPercent,
			BigDecimal discountAmount,
			BigDecimal lineTotal) {
	}

}
