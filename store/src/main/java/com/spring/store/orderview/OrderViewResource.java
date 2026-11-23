package com.spring.store.orderview;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderViewResource {

	private final OrderViewService orderViewService;

	public OrderViewResource(OrderViewService orderViewService) {
		this.orderViewService = orderViewService;
	}

	// admin (USER role): every order with its customer's email and total
	@GetMapping("/admin/orders")
	public List<OrderSummary> getAllOrders() {
		return orderViewService.listOrders();
	}

	// admin (USER role): one order's item lines
	@GetMapping("/admin/orders/{id}")
	public OrderDetails getOrder(@PathVariable int id) {
		return orderViewService.getDetails(id);
	}

	// customers: email + order number -> that order (POST so the email isn't in the URL/logs)
	@PostMapping("/orders/lookup")
	public OrderDetails lookupOrder(@RequestBody OrderLookupRequest request) {
		return orderViewService.lookup(request);
	}

}
