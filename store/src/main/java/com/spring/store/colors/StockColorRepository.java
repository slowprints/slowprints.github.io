package com.spring.store.colors;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StockColorRepository extends JpaRepository<StockColor, Integer> {

	List<StockColor> findByAvailableTrue();

}
