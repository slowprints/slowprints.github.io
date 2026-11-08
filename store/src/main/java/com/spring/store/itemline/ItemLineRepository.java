package com.spring.store.itemline;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemLineRepository extends JpaRepository<ItemLine, Integer> {

	// all item lines belonging to a particular parent item (e.g. all keychains)
	List<ItemLine> findByItemId(int itemId);

}
