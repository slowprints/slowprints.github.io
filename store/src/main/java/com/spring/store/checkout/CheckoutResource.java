package com.spring.store.checkout;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CheckoutResource {

	private final CheckoutService checkoutService;

	public CheckoutResource(CheckoutService checkoutService) {
		this.checkoutService = checkoutService;
	}

	// submit the cart: creates (or reuses) the customer, then the order and its order item lines
	@PostMapping("/checkout")
	@ResponseStatus(HttpStatus.CREATED)
	public CheckoutResponse checkout(@RequestBody CheckoutRequest request) {
		return checkoutService.checkout(request);
	}

}
