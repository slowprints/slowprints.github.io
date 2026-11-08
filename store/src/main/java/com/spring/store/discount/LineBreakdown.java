package com.spring.store.discount;

import java.math.BigDecimal;

// price breakdown for a single order line; discountPercent is 0 when no discount applied
public record LineBreakdown(
		int itemLineId,
		int quantity,
		BigDecimal unitPrice,
		BigDecimal lineSubtotal,
		double discountPercent,
		BigDecimal discountAmount,
		BigDecimal lineTotal) {
}
