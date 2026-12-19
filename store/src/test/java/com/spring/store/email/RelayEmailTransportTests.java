package com.spring.store.email;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.spring.store.checkout.CheckoutRequest;
import com.spring.store.checkout.CheckoutResponse;
import com.spring.store.checkout.CheckoutService;
import com.spring.store.items.Color;
import com.spring.store.order.OrderRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.json.JsonMapper;

// Places real orders with the app configured for the Apps Script relay, against a fake relay that
// behaves like Google's: the POST is answered with a 302 redirect, and the JSON result is fetched with a GET.
@SpringBootTest(properties = {
	"spring.datasource.url=jdbc:h2:mem:relaytest;DB_CLOSE_DELAY=-1",
	"app.mail.enabled=true",
	"app.mail.relay-secret=" + RelayEmailTransportTests.SECRET,
})
@ExtendWith(OutputCaptureExtension.class)
class RelayEmailTransportTests {

	static final String SECRET = "0123456789abcdef0123456789abcdef0123";

	// fake Apps Script web app
	static final HttpServer relay;
	static final List<String> posts = new CopyOnWriteArrayList<>();
	static final List<String> methods = new CopyOnWriteArrayList<>();
	static volatile String nextResult = "{\"ok\":true}";

	static {
		try {
			relay = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
		relay.createContext("/macros/s/test/exec", exchange -> {
			methods.add(exchange.getRequestMethod());
			posts.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			exchange.getResponseHeaders().add("Location", "/macros/echo?user_content_key=abc");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		relay.createContext("/macros/echo", exchange -> {
			methods.add(exchange.getRequestMethod());
			respond(exchange, nextResult);
		});
		relay.start();
	}

	@DynamicPropertySource
	static void relayUrl(DynamicPropertyRegistry registry) {
		registry.add("app.mail.relay-url",
			() -> "http://localhost:" + relay.getAddress().getPort() + "/macros/s/test/exec");
	}

	@AfterAll
	static void stopRelay() {
		relay.stop(0);
	}

	@Autowired
	CheckoutService checkoutService;

	@Autowired
	OrderRepository orderRepository;

	@Autowired
	EmailTransport transport;

	@BeforeEach
	void reset() {
		posts.clear();
		methods.clear();
		nextResult = "{\"ok\":true}";
	}

	@Test
	void relayIsUsedWhenConfigured() {
		assertEquals("Google Apps Script relay", transport.description());
	}

	@Test
	void checkoutSendsConfirmationThroughRelay(CapturedOutput output) throws Exception {
		CheckoutResponse response = checkoutService.checkout(new CheckoutRequest(
			"Nami", "Cat", "77 Orange Town Rd", "nami@example.com", null,
			List.of(new CheckoutRequest.Line(2, 6, Color.PINK))));

		waitFor(() -> output.getOut().contains("Order #" + response.orderId() + " confirmation sent"));

		assertEquals(1, posts.size());
		@SuppressWarnings("unchecked")
		Map<String, Object> body = JsonMapper.builder().build().readValue(posts.get(0), Map.class);
		assertEquals(SECRET, body.get("secret"));
		assertEquals("nami@example.com", body.get("to"));
		assertEquals("Your Slow Prints order #" + response.orderId(), body.get("subject"));
		assertTrue(((String) body.get("text")).startsWith("Hello Nami,"), (String) body.get("text"));
		assertTrue(((String) body.get("text")).contains("6 x Keychain (Size 2, Pink)  $2.70 (10% off)"));
		assertTrue(((String) body.get("html")).contains("Order #" + response.orderId()));
		assertEquals("Slow Prints", body.get("fromName"));
		assertEquals("keith.dang11@proton.me", body.get("replyTo"));
		// POST to the web app, then the redirect followed with GET (how Apps Script returns results)
		assertEquals(List.of("POST", "GET"), methods);
		assertTrue(output.getOut().contains("via Google Apps Script relay"));
	}

	@Test
	void relayRefusalIsLoggedAndOrderIsKept(CapturedOutput output) throws Exception {
		nextResult = "{\"ok\":false,\"error\":\"daily email quota used up\"}";

		CheckoutResponse response = checkoutService.checkout(new CheckoutRequest(
			"Zoro", "Roronoa", "3 Sword St", "zoro@example.com", null,
			List.of(new CheckoutRequest.Line(1, 1, Color.GREEN))));

		waitFor(() -> output.getOut().contains("Order #" + response.orderId() + " confirmation email failed"));
		assertTrue(output.getOut().contains("daily email quota used up"));
		assertTrue(orderRepository.existsById(response.orderId()), "order must be kept even if the email fails");
		assertTrue(!output.getOut().contains(SECRET), "the relay secret must never be logged");
	}

	@Test
	void rejectsUnsafeSettings() {
		assertThrows(IllegalStateException.class, () -> new RelayEmailTransport(
			settings("http://example.com/exec", SECRET)));          // plain http to a real host
		assertThrows(IllegalStateException.class, () -> new RelayEmailTransport(
			settings("https://script.google.com/macros/s/x/exec", "too-short")));
		assertFalse(settings("https://script.google.com/macros/s/x/exec", SECRET).toString().contains(SECRET),
			"the relay secret must never appear in toString");
	}

	private static EmailSettings settings(String url, String secret) {
		return new EmailSettings(true, "a@b.co", "Slow Prints", "a@b.co", "pay@b.co", url, secret);
	}

	private static void respond(HttpExchange exchange, String json) throws IOException {
		byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(200, bytes.length);
		exchange.getResponseBody().write(bytes);
		exchange.close();
	}

	private static void waitFor(java.util.function.BooleanSupplier condition) throws InterruptedException {
		long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
		while (!condition.getAsBoolean()) {
			if (System.nanoTime() > deadline) {
				throw new AssertionError("timed out waiting for the email to be processed");
			}
			TimeUnit.MILLISECONDS.sleep(50);
		}
	}

}
