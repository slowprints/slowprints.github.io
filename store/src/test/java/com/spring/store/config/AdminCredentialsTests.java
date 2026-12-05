package com.spring.store.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AdminCredentialsTests {

	private static final String H2 = "jdbc:h2:mem:store;DB_CLOSE_DELAY=-1";
	private static final String NEON = "jdbc:postgresql://ep-example-pooler.us-east-1.aws.neon.tech/neondb?sslmode=require";

	@Test
	void localH2FallsBackToDevPassword() {
		assertEquals("{noop}world", AdminCredentials.encodedPassword(null, H2));
		assertEquals("{noop}world", AdminCredentials.encodedPassword("  ", H2));
	}

	@Test
	void realDatabaseRequiresAPassword() {
		assertThrows(IllegalStateException.class, () -> AdminCredentials.encodedPassword(null, NEON));
		assertThrows(IllegalStateException.class, () -> AdminCredentials.encodedPassword("", NEON));
	}

	@Test
	void realDatabaseRejectsShortPasswords() {
		assertThrows(IllegalStateException.class, () -> AdminCredentials.encodedPassword("world", NEON));
		assertEquals("{noop}a-long-enough-pw", AdminCredentials.encodedPassword("a-long-enough-pw", NEON));
	}

	@Test
	void encodedPasswordsArePassedThrough() {
		String bcrypt = "{bcrypt}$2a$10$abcdefghijklmnopqrstuuJ0a8pH8rN3rQ8rQ8rQ8rQ8rQ8rQ8rQ8";
		assertEquals(bcrypt, AdminCredentials.encodedPassword(bcrypt, NEON));
	}

}
