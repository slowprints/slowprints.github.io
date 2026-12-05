package com.spring.store.config;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import org.apache.commons.logging.Log;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.logging.DeferredLogFactory;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Points the app at Neon (Lakebase Postgres) when a connection string is available; otherwise the
 * in-memory H2 database from application.properties is used, exactly as before.
 *
 * Where the connection strings come from, first match wins:
 *   1. environment variables DATABASE_URL / DATABASE_URL_UNPOOLED (e.g. set on the hosting service)
 *   2. a .env file written by the Neon CLI ("neon env pull" / "neon deploy" -> ../.env.local)
 *
 * Neon gives two strings for the same database (see the neon-postgres agent skill):
 *   DATABASE_URL          pooled (PgBouncer)  -> the app's normal queries
 *   DATABASE_URL_UNPOOLED direct              -> Flyway schema migrations
 *
 * Neon strings look like postgresql://user:password@host/db?sslmode=require. The Postgres JDBC driver
 * wants jdbc:postgresql://host/db?... with the user and password passed separately, so this converts.
 * Passwords are never logged.
 */
public class NeonDatabaseEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

	static final String ENV_FILES_PROPERTY = "app.database.env-files";
	private static final String DEFAULT_ENV_FILES = "../.env.local,.env.local";

	private final Log log;

	public NeonDatabaseEnvironmentPostProcessor(DeferredLogFactory logFactory) {
		this.log = logFactory.getLog(NeonDatabaseEnvironmentPostProcessor.class);
	}

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		String pooled = blankToNull(environment.getProperty("DATABASE_URL"));
		String direct = blankToNull(environment.getProperty("DATABASE_URL_UNPOOLED"));
		String source = "environment variables";

		if (pooled == null) {
			for (Path file : envFiles(environment.getProperty(ENV_FILES_PROPERTY, DEFAULT_ENV_FILES))) {
				Map<String, String> values = readEnvFile(file);
				pooled = blankToNull(values.get("DATABASE_URL"));
				if (pooled != null) {
					direct = blankToNull(values.get("DATABASE_URL_UNPOOLED"));
					source = file.normalize().toString();
					break;
				}
			}
		}

		if (pooled == null) {
			log.info("Database: in-memory H2 (no DATABASE_URL found; data resets on restart)");
			return;
		}

		JdbcConnection app = JdbcConnection.parse(pooled);
		JdbcConnection migrations = direct != null ? JdbcConnection.parse(direct) : app;

		Map<String, Object> props = new LinkedHashMap<>();
		props.put("spring.datasource.url", app.url());
		props.put("spring.datasource.username", app.username());
		props.put("spring.datasource.password", app.password());
		props.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
		props.put("spring.flyway.url", migrations.url());
		props.put("spring.flyway.user", migrations.username());
		props.put("spring.flyway.password", migrations.password());
		// real data only: the sample customers/orders in db/devdata stay on local H2
		props.put("spring.flyway.locations", "classpath:db/migration");
		props.put("spring.h2.console.enabled", "false");
		environment.getPropertySources().addFirst(new MapPropertySource("neonDatabase", props));

		log.info("Database: Neon Postgres " + app.host() + "/" + app.database() + " (from " + source
			+ "; app uses the pooled connection, migrations use the "
			+ (direct != null ? "direct" : "pooled") + " connection)");
	}

	@Override
	public int getOrder() {
		// after application.properties is loaded; the values above still win because they're added first
		return Ordered.LOWEST_PRECEDENCE;
	}

	private static List<Path> envFiles(String setting) {
		if (setting == null || setting.isBlank() || setting.trim().equalsIgnoreCase("none")) {
			return List.of();
		}
		return java.util.Arrays.stream(setting.split(","))
			.map(String::trim).filter(s -> !s.isEmpty()).map(Path::of).toList();
	}

	// KEY=VALUE lines; "export " prefixes, comments and surrounding quotes are handled
	static Map<String, String> readEnvFile(Path file) {
		Map<String, String> values = new LinkedHashMap<>();
		if (!Files.isRegularFile(file)) {
			return values;
		}
		try {
			for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
				String line = raw.strip();
				if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
					continue;
				}
				if (line.startsWith("export ")) {
					line = line.substring("export ".length()).strip();
				}
				int eq = line.indexOf('=');
				String key = line.substring(0, eq).strip();
				String value = line.substring(eq + 1).strip();
				if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
						|| value.startsWith("'") && value.endsWith("'"))) {
					value = value.substring(1, value.length() - 1);
				}
				values.put(key, value);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + file, e);
		}
		return values;
	}

	private static String blankToNull(String s) {
		return s == null || s.isBlank() ? null : s.strip();
	}

	/** A Neon/libpq connection string converted for the Postgres JDBC driver. */
	record JdbcConnection(String url, String username, String password, String host, String database) {

		static JdbcConnection parse(String connectionString) {
			URI uri;
			try {
				uri = URI.create(connectionString);
			} catch (IllegalArgumentException e) {
				throw new IllegalStateException("DATABASE_URL is not a valid postgresql:// connection string");
			}
			String scheme = uri.getScheme();
			if (!"postgresql".equals(scheme) && !"postgres".equals(scheme)) {
				throw new IllegalStateException("DATABASE_URL must start with postgresql:// (got " + scheme + "://)");
			}
			String userInfo = uri.getRawUserInfo();
			if (userInfo == null || uri.getHost() == null) {
				throw new IllegalStateException("DATABASE_URL must include a user, password and host");
			}
			int colon = userInfo.indexOf(':');
			String username = decode(colon >= 0 ? userInfo.substring(0, colon) : userInfo);
			String password = colon >= 0 ? decode(userInfo.substring(colon + 1)) : null;
			String database = decode(uri.getRawPath() == null ? "" : uri.getRawPath().replaceFirst("^/", ""));

			StringJoiner query = new StringJoiner("&");
			if (uri.getRawQuery() != null) {
				for (String param : uri.getRawQuery().split("&")) {
					if (param.isEmpty()) continue;
					// libpq spells it channel_binding; the JDBC driver calls it channelBinding
					query.add(param.startsWith("channel_binding=") ? "channelBinding=" + param.substring(16) : param);
				}
			}
			String hostPort = uri.getHost() + (uri.getPort() > 0 ? ":" + uri.getPort() : "");
			String url = "jdbc:postgresql://" + hostPort + "/" + database
				+ (query.length() > 0 ? "?" + query : "");
			return new JdbcConnection(url, username, password, uri.getHost(), database);
		}

		private static String decode(String s) {
			return URLDecoder.decode(s.replace("+", "%2B"), StandardCharsets.UTF_8);
		}

		// never print the password
		@Override
		public String toString() {
			return "JdbcConnection[" + host + "/" + database + ", user=" + username + "]";
		}
	}

}
