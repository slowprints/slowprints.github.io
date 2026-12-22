package com.spring.store.discount;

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
public class DiscountRuleJpaResource {

	private final DiscountRuleRepository discountRuleRepository;

	public DiscountRuleJpaResource(DiscountRuleRepository discountRuleRepository) {
		this.discountRuleRepository = discountRuleRepository;
	}

	@GetMapping("/discountrules")
	public List<DiscountRule> getAllDiscountRules() {
		return discountRuleRepository.findAll();
	}

	@GetMapping("/discountrules/{id}")
	public DiscountRule getDiscountRule(@PathVariable int id) {
		return discountRuleRepository.findById(id).orElse(null);
	}

	@PostMapping("/discountrules")
	public ResponseEntity<DiscountRule> createDiscountRule(@RequestBody DiscountRule discountRule) {
		requirePriceUnlessUniversal(discountRule);
		DiscountRule saved = discountRuleRepository.save(discountRule);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(saved.getId())
			.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/discountrules/{id}")
	public DiscountRule updateDiscountRule(@PathVariable int id, @RequestBody DiscountRule discountRule) {
		if (!discountRuleRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "DiscountRule " + id + " not found");
		}
		requirePriceUnlessUniversal(discountRule);
		discountRule.setId(id);
		return discountRuleRepository.save(discountRule);
	}

	@DeleteMapping("/discountrules/{id}")
	public ResponseEntity<Void> deleteDiscountRule(@PathVariable int id) {
		if (!discountRuleRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "DiscountRule " + id + " not found");
		}
		discountRuleRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	// a price rule needs a price; a universal rule (applyAll) doesn't use one
	private void requirePriceUnlessUniversal(DiscountRule rule) {
		if (!rule.isBApplyAll() && rule.getPrice() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"price is required unless applyAll is true");
		}
	}

}
