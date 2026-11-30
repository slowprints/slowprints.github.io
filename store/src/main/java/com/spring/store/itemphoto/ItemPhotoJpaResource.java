package com.spring.store.itemphoto;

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
public class ItemPhotoJpaResource {

	private final ItemPhotoRepository itemPhotoRepository;

	public ItemPhotoJpaResource(ItemPhotoRepository itemPhotoRepository) {
		this.itemPhotoRepository = itemPhotoRepository;
	}

	// all photos of all items, in display order
	@GetMapping("/itemphoto")
	public List<ItemPhoto> getAllItemPhotos() {
		return itemPhotoRepository.findAllByOrderByItemIdAscSortOrderAscIdAsc();
	}

	// one item's photos, in display order
	@GetMapping("/itemphoto/item/{id}")
	public List<ItemPhoto> getItemPhotos(@PathVariable("id") int itemId) {
		return itemPhotoRepository.findByItemIdOrderBySortOrderAscIdAsc(itemId);
	}

	@GetMapping("/itemphoto/{id}")
	public ItemPhoto getItemPhoto(@PathVariable int id) {
		return itemPhotoRepository.findById(id).orElse(null);
	}

	@PostMapping("/itemphoto")
	public ResponseEntity<ItemPhoto> createItemPhoto(@RequestBody ItemPhoto itemPhoto) {
		validate(itemPhoto);
		ItemPhoto saved = itemPhotoRepository.save(itemPhoto);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(saved.getId())
			.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/itemphoto/{id}")
	public ItemPhoto updateItemPhoto(@PathVariable int id, @RequestBody ItemPhoto itemPhoto) {
		if (!itemPhotoRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ItemPhoto " + id + " not found");
		}
		validate(itemPhoto);
		itemPhoto.setId(id);
		return itemPhotoRepository.save(itemPhoto);
	}

	@DeleteMapping("/itemphoto/{id}")
	public ResponseEntity<Void> deleteItemPhoto(@PathVariable int id) {
		if (!itemPhotoRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ItemPhoto " + id + " not found");
		}
		itemPhotoRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	// the url ends up in an <img src>, so only allow site paths ("/photos/...") or https links
	private void validate(ItemPhoto photo) {
		String url = photo.getUrl();
		if (url == null || !(url.startsWith("/") && !url.startsWith("//") || url.startsWith("https://"))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Photo url must be a site path like /photos/name.jpg or an https:// link");
		}
	}

}
