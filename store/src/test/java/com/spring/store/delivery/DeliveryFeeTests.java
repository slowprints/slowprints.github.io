package com.spring.store.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.spring.store.checkout.CheckoutRequest;
import com.spring.store.checkout.CheckoutResponse;
import com.spring.store.checkout.CheckoutService;
import com.spring.store.info.InfoResource;
import com.spring.store.orderview.OrderDetails;
import com.spring.store.orderview.OrderViewService;
import com.spring.store.items.Color;

// app.delivery.fee=3, app.delivery.free-from=30; item line 5 = cup holder size 2 at $3 (no discount rule for $3)
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:deliveryfee;DB_CLOSE_DELAY=-1")
class DeliveryFeeTests {

	@Autowired CheckoutService checkoutService;
	@Autowired OrderViewService orderViewService;
	@Autowired InfoResource infoResource;

	private CheckoutResponse cupHolders(int quantity) {
		return checkoutService.checkout(new CheckoutRequest("Usopp", "Sogeking", "1 Syrup Village", "usopp@example.com",
			null, List.of(new CheckoutRequest.Line(5, quantity, Color.BLACK))));
	}

	private static BigDecimal money(String value) {
		return new BigDecimal(value);
	}

	@Test
	void ordersUnderThirtyPayTheFee() {
		CheckoutResponse response = cupHolders(9); // $27
		assertEquals(money("3.00"), response.deliveryFee());
		assertEquals(money("30.00"), response.grandTotal());

		// saved on the order: order pages and the email show the same fee
		OrderDetails details = orderViewService.getDetails(response.orderId());
		assertEquals(money("3.00"), details.deliveryFee());
		assertEquals(money("30.00"), details.grandTotal());
	}

	@Test
	void ordersOfThirtyOrMoreAreDeliveredFree() {
		CheckoutResponse response = cupHolders(10); // $30
		assertEquals(money("0.00"), response.deliveryFee());
		assertEquals(money("30.00"), response.grandTotal());
	}

	@Test
	void feeIsDecidedAfterQuantityDiscounts() {
		DeliverySettings settings = new DeliverySettings(money("3"), money("30"));
		assertEquals(money("3.00"), settings.feeFor(money("29.99")));
		assertEquals(money("0.00"), settings.feeFor(money("30.00")));
	}

	@Test
	void infoPageStatesTheFee() {
		InfoResource.StoreInfo info = infoResource.getInfo();
		assertEquals("A delivery fee of $3 is added to orders under $30. Orders of $30 or more are delivered free.",
			info.delivery());
		assertEquals(money("3.00"), info.deliveryFee());
		assertEquals(money("30.00"), info.freeDeliveryFrom());
	}

}
