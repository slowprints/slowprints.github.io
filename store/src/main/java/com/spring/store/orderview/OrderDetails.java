package com.spring.store.orderview;

import java.math.BigDecimal;
import java.util.List;

import com.spring.store.items.Color;
import com.spring.store.items.Font;

// one order with its customer, every order item line, and totals (after quantity discounts)
public record OrderDetails(
		int orderId,
		boolean processed,
		Customer customer,
		String streetAddress,
		String description, // the customer's note from checkout; null if none
		List<Line> lines,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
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
			Color color,
			String customText,
			Font customFont,
			BigDecimal unitPrice,
			BigDecimal lineSubtotal,
			double discountPercent,
			BigDecimal discountAmount,
			BigDecimal lineTotal) {
	}

}
