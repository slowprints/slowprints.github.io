package com.spring.store.checkout;

import java.math.BigDecimal;

// result of a successful checkout; totals include any quantity discounts
public record CheckoutResponse(
		int orderId,
		int customerId,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
		BigDecimal grandTotal) {
}
