package com.spring.store.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// The admin password comes from the ADMIN_PASSWORD environment variable, never from code (the repo is public).
//   - real database (Neon): ADMIN_PASSWORD is required and must be at least 12 characters,
//     otherwise the app refuses to start
//   - local in-memory H2 (sample data only): falls back to "world" so local development just works
// The value may be plain text, or an already-encoded Spring Security password such as {bcrypt}$2a$10$...
final class AdminCredentials {

	private static final Logger log = LoggerFactory.getLogger(AdminCredentials.class);
	static final int MIN_LENGTH = 12;
	static final String LOCAL_DEV_PASSWORD = "world";

	private AdminCredentials() {
	}

	static String encodedPassword(String password, String datasourceUrl) {
		boolean localH2 = datasourceUrl != null && datasourceUrl.startsWith("jdbc:h2:");
		if (password == null || password.isBlank()) {
			if (localH2) {
				log.warn("ADMIN_PASSWORD not set: using the local development admin password (H2 sample data only)");
				return "{noop}" + LOCAL_DEV_PASSWORD;
			}
			throw new IllegalStateException(
				"ADMIN_PASSWORD must be set when using a real database (it protects customer orders and addresses)");
		}
		if (password.startsWith("{")) {
			return password; // already encoded, e.g. {bcrypt}...
		}
		if (!localH2 && password.length() < MIN_LENGTH) {
			throw new IllegalStateException("ADMIN_PASSWORD must be at least " + MIN_LENGTH + " characters");
		}
		return "{noop}" + password;
	}

}
