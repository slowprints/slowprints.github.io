package com.spring.store.discount;

import java.math.BigDecimal;
import java.util.List;

// full price breakdown for an order, computed on read (only the delivery fee is stored, on the order)
public record OrderDiscountBreakdown(
		int orderId,
		List<LineBreakdown> lines,
		BigDecimal orderSubtotal,
		BigDecimal totalDiscount,
		BigDecimal deliveryFee, // 0 when delivery is free
		BigDecimal grandTotal) { // items after discounts + delivery fee

	// what the items cost after quantity discounts (no delivery fee)
	public BigDecimal itemsTotal() {
		return orderSubtotal.subtract(totalDiscount);
	}

}
