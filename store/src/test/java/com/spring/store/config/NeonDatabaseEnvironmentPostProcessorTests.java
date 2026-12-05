package com.spring.store.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.spring.store.config.NeonDatabaseEnvironmentPostProcessor.JdbcConnection;

// made-up connection strings only; no real credentials
class NeonDatabaseEnvironmentPostProcessorTests {

	@Test
	void convertsNeonConnectionStringToJdbc() {
		JdbcConnection c = JdbcConnection.parse(
			"postgresql://shop_owner:s3cr3t@ep-cool-name-123456-pooler.c-2.us-east-2.aws.neon.tech/neondb"
				+ "?sslmode=require&channel_binding=require");

		assertEquals("jdbc:postgresql://ep-cool-name-123456-pooler.c-2.us-east-2.aws.neon.tech/neondb"
			+ "?sslmode=require&channelBinding=require", c.url());
		assertEquals("shop_owner", c.username());
		assertEquals("s3cr3t", c.password());
		assertEquals("neondb", c.database());
	}

	@Test
	void keepsPortAndDecodesSpecialCharacters() {
		JdbcConnection c = JdbcConnection.parse("postgres://u%40x:p%2Fa+ss@localhost:5433/my%20db");

		assertEquals("jdbc:postgresql://localhost:5433/my db", c.url());
		assertEquals("u@x", c.username());
		assertEquals("p/a+ss", c.password()); // a literal + stays a +
	}

	@Test
	void neverPrintsThePassword() {
		JdbcConnection c = JdbcConnection.parse("postgresql://u:topsecret@host/db");
		assertFalse(c.toString().contains("topsecret"), c.toString());
	}

	@Test
	void rejectsNonPostgresUrls() {
		assertThrows(IllegalStateException.class, () -> JdbcConnection.parse("mysql://u:p@host/db"));
		assertThrows(IllegalStateException.class, () -> JdbcConnection.parse("postgresql://host/db"));
	}

	@Test
	void readsEnvFileWrittenByNeonCli(@TempDir Path dir) throws Exception {
		Path file = dir.resolve(".env.local");
		Files.writeString(file, """
			# written by neon env pull
			DATABASE_URL="postgresql://u:p@host-pooler/db?sslmode=require"
			export DATABASE_URL_UNPOOLED='postgresql://u:p@host/db?sslmode=require'
			NEON_BRANCH=production

			""");

		Map<String, String> values = NeonDatabaseEnvironmentPostProcessor.readEnvFile(file);

		assertEquals("postgresql://u:p@host-pooler/db?sslmode=require", values.get("DATABASE_URL"));
		assertEquals("postgresql://u:p@host/db?sslmode=require", values.get("DATABASE_URL_UNPOOLED"));
		assertEquals("production", values.get("NEON_BRANCH"));
	}

	@Test
	void missingEnvFileIsEmpty(@TempDir Path dir) {
		assertEquals(Map.of(), NeonDatabaseEnvironmentPostProcessor.readEnvFile(dir.resolve("nope")));
	}

}
