package com.spring.store.itemphoto;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemPhotoRepository extends JpaRepository<ItemPhoto, Integer> {

	// every photo, grouped by item and in display order (for the Items page)
	List<ItemPhoto> findAllByOrderByItemIdAscSortOrderAscIdAsc();

	// one item's photos in display order (for the item page gallery)
	List<ItemPhoto> findByItemIdOrderBySortOrderAscIdAsc(int itemId);

}
