package com.spring.store.colors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import com.spring.store.checkout.CheckoutRequest;
import com.spring.store.checkout.CheckoutService;
import com.spring.store.items.Color;
import com.spring.store.order.OrderRepository;

// Item 1 (bookmark) has its own colors BLACK, WHITE, BLUE, GREEN, RED (item_color).
// The shared "colors" table starts with PINK in stock and YELLOW out of stock.
class ColorCheckoutTests {

	private static CheckoutRequest order(Color color, String description) {
		return new CheckoutRequest("Usopp", "God", "1 Sniper Way", "usopp@example.com", description,
			List.of(new CheckoutRequest.Line(1, 1, color)));
	}

	@Nested
	@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:colorshared;DB_CLOSE_DELAY=-1")
	class SharedColors {

		@Autowired CheckoutService checkoutService;
		@Autowired StockColorResource colorResource;
		@Autowired StockColorRepository stockColorRepository;
		@Autowired OrderRepository orderRepository;

		@Test
		void colorsEndpointListsInStockColorsInDisplayOrder() {
			StockColorResource.ColorOptions options = colorResource.getColors();
			assertFalse(options.perItem());
			assertEquals(List.of(Color.BLACK, Color.WHITE, Color.BROWN, Color.GREY, Color.SILVER, Color.BLUE,
				Color.GREEN, Color.RED, Color.PINK), options.available());
		}

		@Test
		void anyInStockColorWorksForAnyItem() {
			// PINK isn't one of the bookmark's own colors, but it's in stock
			int orderId = checkoutService.checkout(order(Color.PINK, null)).orderId();
			assertNull(orderRepository.findById(orderId).orElseThrow().getDescription());
		}

		@Test
		void outOfStockColorIsRefused() {
			ResponseStatusException e = assertThrows(ResponseStatusException.class,
				() -> checkoutService.checkout(order(Color.YELLOW, null)));
			assertTrue(e.getReason().contains("not available in YELLOW"), e.getReason());
		}

		@Test
		void turningAColorOffTakesEffect() {
			StockColor black = stockColorRepository.findAll().stream()
				.filter(c -> c.getColor() == Color.BLACK).findFirst().orElseThrow();
			black.setAvailable(false);
			stockColorRepository.save(black);
			try {
				assertFalse(colorResource.getColors().available().contains(Color.BLACK));
				assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(order(Color.BLACK, null)));
			} finally {
				black.setAvailable(true);
				stockColorRepository.save(black);
			}
		}

		@Test
		void descriptionIsTrimmedAndSaved() {
			int orderId = checkoutService.checkout(order(Color.RED, "  Gift wrap please  ")).orderId();
			assertEquals("Gift wrap please", orderRepository.findById(orderId).orElseThrow().getDescription());

			int blankId = checkoutService.checkout(order(Color.RED, "   ")).orderId();
			assertNull(orderRepository.findById(blankId).orElseThrow().getDescription());

			assertThrows(ResponseStatusException.class,
				() -> checkoutService.checkout(order(Color.RED, "x".repeat(1001))));
		}

	}

	@Nested
	@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:colorperitem;DB_CLOSE_DELAY=-1",
		"app.colors.per-item=true",
	})
	class PerItemColors {

		@Autowired CheckoutService checkoutService;
		@Autowired StockColorResource colorResource;

		@Test
		void onlyTheItemsOwnColorsAreAccepted() {
			assertTrue(colorResource.getColors().perItem());
			checkoutService.checkout(order(Color.BLUE, null)); // one of the bookmark's colors
			assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(order(Color.PINK, null)));
		}

	}

}
