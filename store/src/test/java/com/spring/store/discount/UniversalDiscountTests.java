package com.spring.store.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.spring.store.checkout.CheckoutRequest;
import com.spring.store.checkout.CheckoutService;
import com.spring.store.items.Color;

// Seeded catalog (V2): item line 1 bookmark $1.00, 2 keychain size 2 $0.50, 3 keychain size 1 $0.40.
// Seeded price rule: $0.50 lines, 5+ -> 10% off.
@SpringBootTest(properties = { "spring.datasource.url=jdbc:h2:mem:universaldiscount;DB_CLOSE_DELAY=-1", "app.delivery.fee=0" }) // discounts only, no delivery fee
@AutoConfigureMockMvc
class UniversalDiscountTests {

	@Autowired CheckoutService checkoutService;
	@Autowired DiscountService discountService;
	@Autowired DiscountRuleRepository ruleRepository;
	@Autowired MockMvc mvc;

	private final List<Integer> createdRuleIds = new ArrayList<>();

	@AfterEach
	void removeCreatedRules() {
		ruleRepository.deleteAllById(createdRuleIds);
		createdRuleIds.clear();
	}

	private void universalRule(int minQuantity, double percent, boolean active) {
		createdRuleIds.add(ruleRepository.save(new DiscountRule(null, minQuantity, percent, active, true)).getId());
	}

	// places an order of (itemLineId, quantity) pairs and returns its discount breakdown
	private OrderDiscountBreakdown order(int... lineIdAndQty) {
		List<CheckoutRequest.Line> lines = new ArrayList<>();
		for (int i = 0; i < lineIdAndQty.length; i += 2) {
			lines.add(new CheckoutRequest.Line(lineIdAndQty[i], lineIdAndQty[i + 1], Color.BLACK));
		}
		int orderId = checkoutService.checkout(new CheckoutRequest("Nico", "Robin", "1 Ohara Rd",
			"robin@example.com", null, lines)).orderId();
		return discountService.calculate(orderId);
	}

	private static BigDecimal money(String value) {
		return new BigDecimal(value);
	}

	@Test
	void withoutUniversalRulesPriceRulesStillApply() {
		OrderDiscountBreakdown totals = order(2, 6, 1, 1);
		assertEquals(10.0, totals.lines().get(0).discountPercent());
		assertEquals(0.0, totals.lines().get(1).discountPercent());
		assertEquals(money("3.70"), totals.grandTotal());
	}

	@Test
	void universalRuleCountsEachItemOnItsOwn() {
		universalRule(5, 15, true);
		// keychain: 3 of size 2 ($0.50) + 2 of size 1 ($0.40) = 5 of the same item -> 15% on both lines;
		// 1 bookmark doesn't reach 5 on its own, and the keychains don't count towards it
		OrderDiscountBreakdown totals = order(2, 3, 3, 2, 1, 1);
		assertEquals(15.0, totals.lines().get(0).discountPercent());
		assertEquals(15.0, totals.lines().get(1).discountPercent());
		assertEquals(0.0, totals.lines().get(2).discountPercent());
		// $1.50 + $0.80 + $1.00 = $3.30; discount $0.23 + $0.12 = $0.35
		assertEquals(money("3.30"), totals.orderSubtotal());
		assertEquals(money("0.35"), totals.totalDiscount());
		assertEquals(money("2.95"), totals.grandTotal());
	}

	@Test
	void universalModeSwitchesPriceRulesOff() {
		universalRule(10, 20, true);
		// 6 x $0.50 would qualify for the price rule, but only 6 of the 10 items the universal rule needs
		OrderDiscountBreakdown totals = order(2, 6);
		assertEquals(0.0, totals.lines().get(0).discountPercent());
		assertEquals(money("3.00"), totals.grandTotal());
	}

	@Test
	void highestQualifyingUniversalRuleWins() {
		universalRule(5, 10, true);
		universalRule(10, 20, true);
		assertEquals(10.0, order(1, 9).lines().get(0).discountPercent());
		assertEquals(20.0, order(2, 7, 3, 3).lines().get(1).discountPercent());
	}

	@Test
	void inactiveUniversalRuleLeavesPriceRulesOn() {
		universalRule(2, 50, false);
		OrderDiscountBreakdown totals = order(2, 6);
		assertEquals(10.0, totals.lines().get(0).discountPercent());
	}

	@Test
	void apiRequiresPriceUnlessUniversal() throws Exception {
		mvc.perform(post("/discountrules").with(httpBasic("hello", "world"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"minQuantity\":5,\"discountPercent\":10,\"active\":false,\"applyAll\":false}"))
			.andExpect(status().isBadRequest());

		String created = mvc.perform(post("/discountrules").with(httpBasic("hello", "world"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"minQuantity\":5,\"discountPercent\":10,\"active\":false,\"applyAll\":true}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.applyAll").value(true))
			.andExpect(jsonPath("$.price").doesNotExist())
			.andReturn().getResponse().getContentAsString();
		createdRuleIds.add(Integer.valueOf(created.replaceAll(".*\"id\":(\\d+).*", "$1")));
	}

}
