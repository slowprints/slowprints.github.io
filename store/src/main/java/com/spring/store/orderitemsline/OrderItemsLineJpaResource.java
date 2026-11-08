package com.spring.store.orderitemsline;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.spring.store.items.Item;
import com.spring.store.items.ItemRepository;
import com.spring.store.itemline.ItemLine;
import com.spring.store.itemline.ItemLineRepository;

@RestController
public class OrderItemsLineJpaResource {

	private final OrderItemsLineRepository orderItemsLineRepository;
	private final ItemLineRepository itemLineRepository;
	private final ItemRepository itemRepository;

	public OrderItemsLineJpaResource(OrderItemsLineRepository orderItemsLineRepository,
			ItemLineRepository itemLineRepository, ItemRepository itemRepository) {
		this.orderItemsLineRepository = orderItemsLineRepository;
		this.itemLineRepository = itemLineRepository;
		this.itemRepository = itemRepository;
	}

	@GetMapping("/orderitemlines")
	public List<OrderItemsLine> getAllOrderItemLines() {
		return orderItemsLineRepository.findAll();
	}

	// all order item lines for a given parent order (e.g. everything in order 1)
	@GetMapping("/orderitemlines/order/{id}")
	public List<OrderItemsLine> getOrderItemLines(@PathVariable("id") int orderId) {
		return orderItemsLineRepository.findByOrderId(orderId);
	}

	// a single order item line by its own id
	@GetMapping("/orderitemlines/{id}")
	public OrderItemsLine getOrderItemsLine(@PathVariable int id) {
		return orderItemsLineRepository.findById(id).orElse(null);
	}

	@PostMapping("/orderitemlines")
	public ResponseEntity<OrderItemsLine> createOrderItemsLine(@RequestBody OrderItemsLine orderItemsLine) {
		validateCustomization(orderItemsLine);
		OrderItemsLine saved = orderItemsLineRepository.save(orderItemsLine);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(saved.getId())
			.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/orderitemlines/{id}")
	public OrderItemsLine updateOrderItemsLine(@PathVariable int id, @RequestBody OrderItemsLine orderItemsLine) {
		if (!orderItemsLineRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItemsLine " + id + " not found");
		}
		validateCustomization(orderItemsLine);
		orderItemsLine.setId(id);
		return orderItemsLineRepository.save(orderItemsLine);
	}

	@DeleteMapping("/orderitemlines/{id}")
	public ResponseEntity<Void> deleteOrderItemsLine(@PathVariable int id) {
		if (!orderItemsLineRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItemsLine " + id + " not found");
		}
		orderItemsLineRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	// personalization (text/font) is only allowed for items flagged custom
	private void validateCustomization(OrderItemsLine line) {
		boolean hasText = line.getCustomText() != null && !line.getCustomText().isBlank();
		boolean hasFont = line.getCustomFont() != null;
		if (!hasText && !hasFont) {
			return; // no personalization -> nothing to enforce
		}
		ItemLine itemLine = itemLineRepository.findById(line.getItemLineId()).orElse(null);
		Item item = (itemLine == null) ? null
			: itemRepository.findById(itemLine.getItemId()).orElse(null);
		if (item == null || !item.isCustom()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Personalization (text/font) is only allowed for custom items");
		}
	}

}
