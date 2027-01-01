package com.spring.store.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import com.spring.store.email.OrderConfirmationEmail;
import com.spring.store.items.Color;
import com.spring.store.items.Item;
import com.spring.store.items.ItemRepository;
import com.spring.store.orderitemsline.OrderItemsLine;
import com.spring.store.orderitemsline.OrderItemsLineRepository;
import com.spring.store.orderview.OrderDetails;
import com.spring.store.orderview.OrderViewService;

// item 1 = bookmark (item line 1), item 4 = engraved tag (custom, item line 6)
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:itemoptions;DB_CLOSE_DELAY=-1")
class ItemOptionsCheckoutTests {

	@Autowired CheckoutService checkoutService;
	@Autowired ItemRepository itemRepository;
	@Autowired OrderItemsLineRepository orderItemsLineRepository;
	@Autowired OrderViewService orderViewService;

	@BeforeEach
	void resetBookmark() {
		setBookmark(1, false);
	}

	private void setBookmark(int colourLayers, boolean hasSet) {
		Item bookmark = itemRepository.findById(1).orElseThrow();
		bookmark.setColourLayers(colourLayers);
		bookmark.setBHasSet(hasSet);
		itemRepository.save(bookmark);
	}

	private static CheckoutRequest order(CheckoutRequest.Line line) {
		return new CheckoutRequest("Nami", "Navigator", "1 Orange Town", "nami@example.com", null, List.of(line));
	}

	private static CheckoutRequest.Line bookmark(Color... colors) {
		return new CheckoutRequest.Line(1, 1, List.of(colors), null, false, null);
	}

	private OrderItemsLine onlyLine(int orderId) {
		List<OrderItemsLine> lines = orderItemsLineRepository.findByOrderIdOrderByIdAsc(orderId);
		assertEquals(1, lines.size());
		return lines.get(0);
	}

	private String reason(CheckoutRequest request) {
		return assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(request)).getReason();
	}

	@Test
	void twoLayerItemSavesBaseAndTop() {
		setBookmark(2, false);
		int orderId = checkoutService.checkout(order(bookmark(Color.BLACK, Color.WHITE))).orderId();

		assertEquals(List.of(Color.BLACK, Color.WHITE), onlyLine(orderId).getColors());
		OrderDetails.Line detail = orderViewService.getDetails(orderId).lines().get(0);
		assertEquals(List.of(Color.BLACK, Color.WHITE), detail.colors());
		assertEquals("Bookmark (Black base, white top)", OrderConfirmationEmail.describe(detail));
	}

	@Test
	void fourLayerItemKeepsTheLayerOrder() {
		setBookmark(4, false);
		int orderId = checkoutService.checkout(order(bookmark(Color.WHITE, Color.BLACK, Color.WHITE, Color.RED))).orderId();

		assertEquals(List.of(Color.WHITE, Color.BLACK, Color.WHITE, Color.RED), onlyLine(orderId).getColors());
		assertEquals("Bookmark (White bottom, black, white, red top)",
			OrderConfirmationEmail.describe(orderViewService.getDetails(orderId).lines().get(0)));
	}

	@Test
	void layeredItemNeedsExactlyOneInStockColourPerLayer() {
		setBookmark(3, false);
		assertTrue(reason(order(bookmark(Color.BLACK, Color.WHITE))).contains("Pick 3 colours"));
		assertTrue(reason(order(bookmark(Color.BLACK, Color.WHITE, Color.RED, Color.GREEN))).contains("Pick 3 colours"));
		assertTrue(reason(order(bookmark(Color.BLACK, Color.YELLOW, Color.RED))).contains("not available in YELLOW"));
	}

	@Test
	void singleColourItemRejectsExtraColours() {
		assertTrue(reason(order(bookmark(Color.BLACK, Color.WHITE))).contains("Pick a color"));
	}

	@Test
	void colouredItemStillNeedsAColour() {
		assertTrue(reason(order(new CheckoutRequest.Line(1, 1, null))).contains("Pick a color"));
		assertTrue(reason(order(new CheckoutRequest.Line(1, 1, null, null, false, null))).contains("Pick a color"));
	}

	@Test
	void zeroLayerItemIsOrderedWithoutAColourAndIgnoresColoursSent() {
		setBookmark(0, false);
		// even an out-of-stock colour is fine: it's dropped, not checked
		int orderId = checkoutService.checkout(order(bookmark(Color.YELLOW, Color.WHITE))).orderId();
		assertEquals(List.of(), onlyLine(orderId).getColors());
		assertEquals("Bookmark", OrderConfirmationEmail.describe(orderViewService.getDetails(orderId).lines().get(0)));
	}

	@Test
	void colourLayersMustBeInRange() {
		Item item = itemRepository.findById(1).orElseThrow();
		assertThrows(IllegalArgumentException.class, () -> item.setColourLayers(5));
		assertThrows(IllegalArgumentException.class, () -> item.setColourLayers(-1));
	}

	@Test
	void customItemSavesTheCustomersDescription() {
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(6, 1, List.of(Color.SILVER), "  A tag that says ZORO  ", false, null))).orderId();
		assertEquals("A tag that says ZORO", onlyLine(orderId).getCustomText());
	}

	private void setTagDescriptionRequired(boolean required) {
		Item tag = itemRepository.findById(4).orElseThrow();
		tag.setBCustomRequired(required);
		itemRepository.save(tag);
	}

	@Test
	void customItemDescriptionIsOptionalByDefault() {
		setTagDescriptionRequired(false);
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(6, 1, List.of(Color.SILVER), "   ", false, null))).orderId();
		assertNull(onlyLine(orderId).getCustomText());
	}

	@Test
	void customItemNeedsADescriptionWhenRequired() {
		setTagDescriptionRequired(true);
		try {
			assertTrue(reason(order(new CheckoutRequest.Line(6, 1, List.of(Color.SILVER), "   ", false, null)))
				.contains("description of your engraved tag"));
			assertTrue(reason(order(new CheckoutRequest.Line(6, 1, List.of(Color.SILVER), null, false, null)))
				.contains("description of your engraved tag"));
		} finally {
			setTagDescriptionRequired(false);
		}
	}

	@Test
	void nonCustomItemDropsCustomText() {
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 1, List.of(Color.BLACK), "sneaky", false, null))).orderId();
		assertNull(onlyLine(orderId).getCustomText());
	}

	@Test
	void setIsSavedOnlyForItemsThatOfferSets() {
		int noSets = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 3, List.of(Color.BLACK), null, true, "one of each"))).orderId();
		assertFalse(onlyLine(noSets).isBSet());
		assertNull(onlyLine(noSets).getSetText());

		setBookmark(1, true);
		int withSets = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 3, List.of(Color.BLACK), null, true, " one of each colour "))).orderId();
		OrderItemsLine saved = onlyLine(withSets);
		assertTrue(saved.isBSet());
		assertEquals("one of each colour", saved.getSetText());
		assertEquals("Bookmark (Black) - as a set: \"one of each colour\"",
			OrderConfirmationEmail.describe(orderViewService.getDetails(withSets).lines().get(0)));
	}

}
