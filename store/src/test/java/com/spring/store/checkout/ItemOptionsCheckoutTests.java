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
		setBookmark(false, false);
		setNoColour(false);
	}

	private void setBookmark(boolean dualColour, boolean hasSet) {
		Item bookmark = itemRepository.findById(1).orElseThrow();
		bookmark.setBDualColour(dualColour);
		bookmark.setBHasSet(hasSet);
		itemRepository.save(bookmark);
	}

	private void setNoColour(boolean noColour) {
		Item bookmark = itemRepository.findById(1).orElseThrow();
		bookmark.setBNoColour(noColour);
		itemRepository.save(bookmark);
	}

	private static CheckoutRequest order(CheckoutRequest.Line line) {
		return new CheckoutRequest("Nami", "Navigator", "1 Orange Town", "nami@example.com", null, List.of(line));
	}

	private OrderItemsLine onlyLine(int orderId) {
		List<OrderItemsLine> lines = orderItemsLineRepository.findByOrderIdOrderByIdAsc(orderId);
		assertEquals(1, lines.size());
		return lines.get(0);
	}

	@Test
	void dualColourItemSavesBothColours() {
		setBookmark(true, false);
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 2, Color.BLACK, Color.WHITE, null, false, null))).orderId();

		OrderItemsLine saved = onlyLine(orderId);
		assertEquals(Color.BLACK, saved.getColor());
		assertEquals(Color.WHITE, saved.getTopColor());

		OrderDetails.Line detail = orderViewService.getDetails(orderId).lines().get(0);
		assertEquals(Color.WHITE, detail.topColor());
		assertEquals("Bookmark (Black base, white top)", OrderConfirmationEmail.describe(detail));
	}

	@Test
	void dualColourItemNeedsATopColourThatIsInStock() {
		setBookmark(true, false);
		ResponseStatusException missing = assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(
			order(new CheckoutRequest.Line(1, 1, Color.BLACK))));
		assertTrue(missing.getReason().contains("top colour"), missing.getReason());

		ResponseStatusException outOfStock = assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(
			order(new CheckoutRequest.Line(1, 1, Color.BLACK, Color.YELLOW, null, false, null))));
		assertTrue(outOfStock.getReason().contains("not available in YELLOW"), outOfStock.getReason());
	}

	@Test
	void singleColourItemIgnoresATopColour() {
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 1, Color.BLACK, Color.WHITE, null, false, null))).orderId();
		assertNull(onlyLine(orderId).getTopColor());
	}

	@Test
	void customItemSavesTheCustomersDescription() {
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(6, 1, Color.SILVER, null, "  A tag that says ZORO  ", false, null))).orderId();
		assertEquals("A tag that says ZORO", onlyLine(orderId).getCustomText());
	}

	@Test
	void customItemNeedsADescription() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(
			order(new CheckoutRequest.Line(6, 1, Color.SILVER, null, "   ", false, null))));
		assertTrue(e.getReason().contains("description of your engraved tag"), e.getReason());
	}

	@Test
	void nonCustomItemDropsCustomText() {
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 1, Color.BLACK, null, "sneaky", false, null))).orderId();
		assertNull(onlyLine(orderId).getCustomText());
	}

	@Test
	void setIsSavedOnlyForItemsThatOfferSets() {
		int noSets = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 3, Color.BLACK, null, null, true, "one of each"))).orderId();
		assertFalse(onlyLine(noSets).isBSet());
		assertNull(onlyLine(noSets).getSetText());

		setBookmark(false, true);
		int withSets = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 3, Color.BLACK, null, null, true, " one of each colour "))).orderId();
		OrderItemsLine saved = onlyLine(withSets);
		assertTrue(saved.isBSet());
		assertEquals("one of each colour", saved.getSetText());
		assertEquals("Bookmark (Black) - as a set: \"one of each colour\"",
			OrderConfirmationEmail.describe(orderViewService.getDetails(withSets).lines().get(0)));
	}

	@Test
	void noColourItemIsOrderedWithoutAColour() {
		setNoColour(true);
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 2, null, null, null, false, null))).orderId();
		OrderItemsLine saved = onlyLine(orderId);
		assertNull(saved.getColor());
		assertNull(saved.getTopColor());
		assertEquals("Bookmark", OrderConfirmationEmail.describe(orderViewService.getDetails(orderId).lines().get(0)));
	}

	@Test
	void noColourWinsOverDualColourAndIgnoresColoursSent() {
		setBookmark(true, false);
		setNoColour(true);
		// even an out-of-stock colour is fine: it's dropped, not checked
		int orderId = checkoutService.checkout(order(
			new CheckoutRequest.Line(1, 1, Color.YELLOW, Color.WHITE, null, false, null))).orderId();
		OrderItemsLine saved = onlyLine(orderId);
		assertNull(saved.getColor());
		assertNull(saved.getTopColor());
	}

	@Test
	void colouredItemStillNeedsAColour() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> checkoutService.checkout(
			order(new CheckoutRequest.Line(1, 1, null))));
		assertTrue(e.getReason().contains("Pick a color"), e.getReason());
	}

}
