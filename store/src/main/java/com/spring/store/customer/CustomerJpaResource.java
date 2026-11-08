package com.spring.store.customer;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// read-only for now; customers are created through POST /checkout
@RestController
public class CustomerJpaResource {

	private final CustomerRepository customerRepository;

	public CustomerJpaResource(CustomerRepository customerRepository) {
		this.customerRepository = customerRepository;
	}

	@GetMapping("/customers")
	public List<Customer> getAllCustomers() {
		return customerRepository.findAll();
	}

	@GetMapping("/customers/{id}")
	public Customer getCustomer(@PathVariable int id) {
		return customerRepository.findById(id).orElse(null);
	}

}
