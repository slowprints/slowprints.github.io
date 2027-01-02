package com.spring.store.orderview;

import java.math.BigDecimal;

// one row of the admin order list; grandTotal includes quantity discounts and the delivery fee
public record OrderSummary(
		int orderId,
		String email, // null if the customer row no longer exists
		String firstName,
		String lastName,
		boolean processed,
		int lineCount,
		BigDecimal grandTotal) {
}
