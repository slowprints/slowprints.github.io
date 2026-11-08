package com.spring.store.items;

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

@RestController
public class ItemJpaResource {

	private final ItemRepository itemRepository;

	public ItemJpaResource(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	@GetMapping("/item")
	public List<Item> getAllItems() {
		return itemRepository.findAll();
	}

	@GetMapping("/item/{id}")
	public Item getItem(@PathVariable int id) {
		return itemRepository.findById(id).orElse(null);
	}

	@PostMapping("/item")
	public ResponseEntity<Item> createItem(@RequestBody Item item) {
		Item saved = itemRepository.save(item);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(saved.getId())
			.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/item/{id}")
	public Item updateItem(@PathVariable int id, @RequestBody Item item) {
		if (!itemRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item " + id + " not found");
		}
		item.setId(id);
		return itemRepository.save(item);
	}

	@DeleteMapping("/item/{id}")
	public ResponseEntity<Void> deleteItem(@PathVariable int id) {
		if (!itemRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item " + id + " not found");
		}
		itemRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}
