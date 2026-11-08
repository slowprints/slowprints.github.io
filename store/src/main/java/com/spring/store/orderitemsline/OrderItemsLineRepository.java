package com.spring.store.orderitemsline;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemsLineRepository extends JpaRepository<OrderItemsLine, Integer> {

	// all order item lines belonging to a particular order
	List<OrderItemsLine> findByOrderId(int orderId);

}
