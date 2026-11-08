package com.spring.store.discount;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DiscountCalculationResource {

	private final DiscountService discountService;

	public DiscountCalculationResource(DiscountService discountService) {
		this.discountService = discountService;
	}

	// compute-on-read price breakdown (with discounts) for an order; nothing is persisted
	@GetMapping("/discount/order/{orderId}")
	public OrderDiscountBreakdown getOrderBreakdown(@PathVariable int orderId) {
		return discountService.calculate(orderId);
	}

}
