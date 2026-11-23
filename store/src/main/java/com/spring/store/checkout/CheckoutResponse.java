package com.spring.store.checkout;

import java.math.BigDecimal;

// result of a successful checkout; totals include any quantity discounts
public record CheckoutResponse(
		int orderId,
		int customerId,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
		BigDecimal grandTotal,
		// true when a confirmation email will be sent (false while email is switched off)
		boolean confirmationEmail) {
}
