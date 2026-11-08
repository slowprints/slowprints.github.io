package com.spring.store.discount;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountRuleRepository extends JpaRepository<DiscountRule, Integer> {

	// only active rules are considered when computing discounts
	List<DiscountRule> findByActiveTrue();

}
