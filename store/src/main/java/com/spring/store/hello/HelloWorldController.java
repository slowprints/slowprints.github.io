package com.spring.store.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloWorldController {

	@GetMapping("/helloworld")
	public String helloWorld() {
		return "Hello World";
	}

	@GetMapping("/guest")
	public String guest() {
		return "Guest Page";
	}

}
