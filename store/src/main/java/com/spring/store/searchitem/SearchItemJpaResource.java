package com.spring.store.searchitem;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.spring.store.items.Item;
import com.spring.store.items.ItemRepository;

@RestController
public class SearchItemJpaResource {

	private final ItemRepository itemRepository;

	public SearchItemJpaResource(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	// search items by name; partial and complete, case-insensitive matches
	// e.g. GET /searchitem?name=book  ->  returns "bookmark"
	@GetMapping("/searchitem")
	public List<Item> searchItems(@RequestParam("name") String name) {
		return itemRepository.findByNameContainingIgnoreCase(name);
	}

}
