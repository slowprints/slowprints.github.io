package com.spring.store.orderview;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.spring.store.customer.Customer;
import com.spring.store.customer.CustomerRepository;
import com.spring.store.discount.DiscountService;
import com.spring.store.discount.LineBreakdown;
import com.spring.store.discount.OrderDiscountBreakdown;
import com.spring.store.itemline.ItemLine;
import com.spring.store.itemline.ItemLineRepository;
import com.spring.store.items.Item;
import com.spring.store.items.ItemRepository;
import com.spring.store.order.Order;
import com.spring.store.order.OrderRepository;
import com.spring.store.orderitemsline.OrderItemsLine;
import com.spring.store.orderitemsline.OrderItemsLineRepository;

// read-only views of orders for the admin page and the customer "find my order" lookup
@Service
@Transactional(readOnly = true)
public class OrderViewService {

	// same message whether the order doesn't exist or the email doesn't match,
	// so the lookup can't be used to discover which order numbers exist
	private static final String LOOKUP_NOT_FOUND = "No order found for that email and order number";

	private final OrderRepository orderRepository;
	private final CustomerRepository customerRepository;
	private final OrderItemsLineRepository orderItemsLineRepository;
	private final ItemLineRepository itemLineRepository;
	private final ItemRepository itemRepository;
	private final DiscountService discountService;

	public OrderViewService(OrderRepository orderRepository, CustomerRepository customerRepository,
			OrderItemsLineRepository orderItemsLineRepository, ItemLineRepository itemLineRepository,
			ItemRepository itemRepository, DiscountService discountService) {
		this.orderRepository = orderRepository;
		this.customerRepository = customerRepository;
		this.orderItemsLineRepository = orderItemsLineRepository;
		this.itemLineRepository = itemLineRepository;
		this.itemRepository = itemRepository;
		this.discountService = discountService;
	}

	// admin list: newest order first
	public List<OrderSummary> listOrders() {
		List<Order> orders = new ArrayList<>(orderRepository.findAll());
		orders.sort(Comparator.comparing(Order::getId).reversed());

		Set<Integer> customerIds = orders.stream().map(Order::getCustomerId).collect(Collectors.toSet());
		Map<Integer, Customer> customers = customerRepository.findAllById(customerIds).stream()
			.collect(Collectors.toMap(Customer::getCustomerId, Function.identity()));

		return orders.stream().map(order -> {
			Customer customer = customers.get(order.getCustomerId());
			OrderDiscountBreakdown totals = discountService.calculate(order.getId());
			return new OrderSummary(order.getId(),
				customer != null ? customer.getEmail() : null,
				customer != null ? customer.getFirstName() : null,
				customer != null ? customer.getLastName() : null,
				order.isBProcessed(), totals.lines().size(), totals.grandTotal());
		}).toList();
	}

	// admin detail
	public OrderDetails getDetails(int orderId) {
		Order order = orderRepository.findById(orderId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + orderId + " not found"));
		return toDetails(order, customerRepository.findById(order.getCustomerId()).orElse(null));
	}

	// customer lookup: only returns the order when the email matches the customer who placed it
	public OrderDetails lookup(OrderLookupRequest request) {
		if (request == null || request.email() == null || request.email().isBlank() || request.orderId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and order number are required");
		}
		Order order = orderRepository.findById(request.orderId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, LOOKUP_NOT_FOUND));
		Customer customer = customerRepository.findById(order.getCustomerId()).orElse(null);
		if (customer == null || !customer.getEmail().equalsIgnoreCase(request.email().trim())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, LOOKUP_NOT_FOUND);
		}
		return toDetails(order, customer);
	}

	private OrderDetails toDetails(Order order, Customer customer) {
		// both lists are oldest-line-first, so index i of one matches index i of the other
		List<OrderItemsLine> lines = orderItemsLineRepository.findByOrderIdOrderByIdAsc(order.getId());
		OrderDiscountBreakdown totals = discountService.calculate(order.getId());

		Set<Integer> itemLineIds = lines.stream().map(OrderItemsLine::getItemLineId).collect(Collectors.toSet());
		Map<Integer, ItemLine> itemLines = itemLineRepository.findAllById(itemLineIds).stream()
			.collect(Collectors.toMap(ItemLine::getItemLineId, Function.identity()));
		Set<Integer> itemIds = itemLines.values().stream().map(ItemLine::getItemId).collect(Collectors.toSet());
		Map<Integer, Item> items = itemRepository.findAllById(itemIds).stream()
			.collect(Collectors.toMap(Item::getId, Function.identity()));
		Map<Integer, Boolean> multipleSizes = itemIds.stream()
			.collect(Collectors.toMap(Function.identity(), id -> itemLineRepository.findByItemId(id).size() > 1));

		List<OrderDetails.Line> detailLines = new ArrayList<>();
		for (int i = 0; i < lines.size(); i++) {
			OrderItemsLine line = lines.get(i);
			LineBreakdown price = totals.lines().get(i);
			ItemLine itemLine = itemLines.get(line.getItemLineId());
			Item item = itemLine != null ? items.get(itemLine.getItemId()) : null;
			detailLines.add(new OrderDetails.Line(
				line.getId(), line.getItemLineId(),
				itemLine != null ? itemLine.getItemId() : null,
				item != null ? item.getName() : "Unknown item (line " + line.getItemLineId() + ")",
				itemLine != null ? itemLine.getSize() : null,
				itemLine != null && multipleSizes.getOrDefault(itemLine.getItemId(), false),
				line.getQuantity(), line.getColors(), line.getCustomText(), line.getCustomFont(),
				line.isBSet(), line.getSetText(),
				price.unitPrice(), price.lineSubtotal(), price.discountPercent(),
				price.discountAmount(), price.lineTotal()));
		}

		OrderDetails.Customer customerInfo = customer != null
			? new OrderDetails.Customer(customer.getFirstName(), customer.getLastName(), customer.getEmail())
			: new OrderDetails.Customer(null, null, null);
		return new OrderDetails(order.getId(), order.isBProcessed(), customerInfo, order.getStreetAddress(),
			order.getDescription(), detailLines,
			totals.orderSubtotal(), totals.totalDiscount(), totals.deliveryFee(), totals.grandTotal());
	}

}
