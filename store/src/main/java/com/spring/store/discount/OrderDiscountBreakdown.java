package com.spring.store.discount;

import java.math.BigDecimal;
import java.util.List;

// full discount breakdown for an order, computed on read (never persisted)
public record OrderDiscountBreakdown(
		int orderId,
		List<LineBreakdown> lines,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
		BigDecimal grandTotal) {
}
