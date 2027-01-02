package com.spring.store.checkout;

import java.math.BigDecimal;

// result of a successful checkout; grandTotal = items after quantity discounts + delivery fee
public record CheckoutResponse(
		int orderId,
		int customerId,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
		BigDecimal deliveryFee,
		BigDecimal grandTotal,
		// true when a confirmation email will be sent (false while email is switched off)
		boolean confirmationEmail) {
}
