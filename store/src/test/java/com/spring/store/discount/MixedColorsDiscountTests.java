package com.spring.store.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.spring.store.checkout.CheckoutRequest;
import com.spring.store.checkout.CheckoutService;
import com.spring.store.items.Color;

// Seeded catalog (V2): item line 2 keychain size 2 $0.50, item line 3 keychain size 1 $0.40.
// Seeded price rule: $0.50 lines, 5+ -> 10% off. app.discount.mixed-colors-reduction-percent=50.
@SpringBootTest(properties = { "spring.datasource.url=jdbc:h2:mem:mixedcolors;DB_CLOSE_DELAY=-1", "app.delivery.fee=0" }) // discounts only, no delivery fee
class MixedColorsDiscountTests {

	@Autowired CheckoutService checkoutService;
	@Autowired DiscountService discountService;

	private static CheckoutRequest.Line line(int itemLineId, int quantity, Color... colors) {
		return new CheckoutRequest.Line(itemLineId, quantity, List.of(colors), null, false, null);
	}

	private OrderDiscountBreakdown order(CheckoutRequest.Line... lines) {
		int orderId = checkoutService.checkout(new CheckoutRequest("Nico", "Robin", "1 Ohara Rd",
			"robin@example.com", null, new ArrayList<>(List.of(lines)))).orderId();
		return discountService.calculate(orderId);
	}

	@Test
	void sameSizeInDifferentColoursGetsHalfTheDiscount() {
		OrderDiscountBreakdown totals = order(line(2, 3, Color.BLACK), line(2, 3, Color.RED));
		assertEquals(5.0, totals.lines().get(0).discountPercent());
		assertEquals(5.0, totals.lines().get(1).discountPercent());
		// each $1.50 line: 5% = 7.5 cents, rounded half-up per line to 8 -> $3.00 - $0.16
		assertEquals(new BigDecimal("2.84"), totals.grandTotal());
	}

	@Test
	void sameColourSplitOverLinesKeepsTheFullDiscount() {
		OrderDiscountBreakdown totals = order(line(2, 3, Color.BLACK), line(2, 3, Color.BLACK));
		assertEquals(10.0, totals.lines().get(0).discountPercent());
		assertEquals(10.0, totals.lines().get(1).discountPercent());
	}

	@Test
	void differentSizesInDifferentColoursAreNotAMixture() {
		// line 3 ($0.40) has no rule; line 2 is all black, so it keeps 10%
		OrderDiscountBreakdown totals = order(line(2, 6, Color.BLACK), line(3, 1, Color.RED));
		assertEquals(10.0, totals.lines().get(0).discountPercent());
	}

}
