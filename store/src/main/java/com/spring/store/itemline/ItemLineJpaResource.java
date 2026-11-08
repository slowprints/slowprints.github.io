package com.spring.store.itemline;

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
public class ItemLineJpaResource {

	private final ItemLineRepository itemLineRepository;

	public ItemLineJpaResource(ItemLineRepository itemLineRepository) {
		this.itemLineRepository = itemLineRepository;
	}

	@GetMapping("/itemline")
	public List<ItemLine> getAllItemLines() {
		return itemLineRepository.findAll();
	}

	@GetMapping("/itemline/item/{id}")
	public List<ItemLine> getItemLines(@PathVariable("id") int parentItemId) {
		return itemLineRepository.findByItemId(parentItemId);
	}

	@GetMapping("/itemline/{id}")
	public ItemLine getItemLine(@PathVariable int id) {
		return itemLineRepository.findById(id).orElse(null);
	}

	@PostMapping("/itemline")
	public ResponseEntity<ItemLine> createItemLine(@RequestBody ItemLine itemLine) {
		ItemLine saved = itemLineRepository.save(itemLine);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(saved.getItemLineId())
			.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/itemline/{id}")
	public ItemLine updateItemLine(@PathVariable int id, @RequestBody ItemLine itemLine) {
		if (!itemLineRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ItemLine " + id + " not found");
		}
		itemLine.setItemLineId(id);
		return itemLineRepository.save(itemLine);
	}

	@DeleteMapping("/itemline/{id}")
	public ResponseEntity<Void> deleteItemLine(@PathVariable int id) {
		if (!itemLineRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ItemLine " + id + " not found");
		}
		itemLineRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}
