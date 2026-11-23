package com.spring.store.auth;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthResource {

	public record Me(String username, List<String> roles) {
	}

	// the front end calls this with the typed username/password (HTTP Basic) to check them:
	// 200 + roles if they're right, 401 if not
	@GetMapping("/auth/me")
	public Me me(Authentication authentication) {
		List<String> roles = authentication.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.toList();
		return new Me(authentication.getName(), roles);
	}

}
