package com.spring.store.email;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.spring.store.checkout.CheckoutRequest;
import com.spring.store.checkout.CheckoutResponse;
import com.spring.store.checkout.CheckoutService;
import com.spring.store.items.Color;
import com.spring.store.info.InfoSettings;
import com.spring.store.orderview.OrderDetails;
import com.spring.store.orderview.OrderViewService;

import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

// Places real orders through CheckoutService and checks the confirmation email that arrives
// at GreenMail, an in-memory SMTP server (no real mail is sent).
@SpringBootTest(properties = {
	// own in-memory database: the other test's app context already loaded data.sql into "store"
	"spring.datasource.url=jdbc:h2:mem:emailtest;DB_CLOSE_DELAY=-1",
	"app.mail.enabled=true",
	"spring.mail.host=localhost",
	"spring.mail.port=3025", // GreenMail's test SMTP port
	"spring.mail.username=", // GreenMail needs no login (the default username is SendGrid's "apikey")
	"spring.mail.properties.mail.smtp.auth=false",
	"spring.mail.properties.mail.smtp.starttls.enable=false",
	"spring.mail.properties.mail.smtp.starttls.required=false",
})
class OrderConfirmationEmailTests {

	@RegisterExtension
	static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP);

	@Autowired
	CheckoutService checkoutService;

	@Autowired
	OrderViewService orderViewService;

	@BeforeEach
	void clearInbox() throws Exception {
		greenMail.purgeEmailFromAllMailboxes();
	}

	@Test
	void checkoutSendsConfirmationEmail() throws Exception {
		// 6 x keychain size 2 ($0.50, qualifies for the seeded 10% rule) + 1 bookmark
		CheckoutResponse response = checkoutService.checkout(new CheckoutRequest(
			"Nami", "Cat", "77 Orange Town Rd, Toronto, ON", "nami@example.com",
			"  Please leave it at the side door.\nThanks!  ",
			List.of(new CheckoutRequest.Line(2, 6, Color.PINK), new CheckoutRequest.Line(1, 1, Color.GREEN))));
		assertTrue(response.confirmationEmail());

		assertTrue(greenMail.waitForIncomingEmail(10_000, 1), "no email arrived");
		MimeMessage message = greenMail.getReceivedMessages()[0];

		assertEquals("Your Slow Prints order #" + response.orderId(), message.getSubject());
		assertEquals("nami@example.com", ((InternetAddress) message.getAllRecipients()[0]).getAddress());
		InternetAddress from = (InternetAddress) message.getFrom()[0];
		assertEquals("keith.dang11@proton.me", from.getAddress());
		assertEquals("Slow Prints", from.getPersonal());
		assertEquals("keith.dang11@proton.me", ((InternetAddress) message.getReplyTo()[0]).getAddress());

		String text = findPart(message, "text/plain");
		assertTrue(text.startsWith("Hello Nami,"), text);
		assertTrue(text.contains("Thank you for shopping at Slow Prints. Here is your order summary."), text);
		assertTrue(text.contains("Order #" + response.orderId()), text);
		assertTrue(text.contains("6 x Keychain (Size 2, Pink)  $2.70 (10% off)"), text);
		assertTrue(text.contains("1 x Bookmark (Green)  $1.00"), text);
		assertTrue(text.contains("Subtotal: $4.00"), text);
		assertTrue(text.contains("Quantity discount: -$0.30"), text);
		assertTrue(text.contains("Delivery fee: $3.00"), text); // under $30
		assertTrue(text.contains("Total: $6.70"), text);
		assertTrue(text.contains("Delivery address: 77 Orange Town Rd, Toronto, ON"), text);
		assertTrue(text.contains("Your note: Please leave it at the side door.\nThanks!\n"), text);
		assertTrue(text.contains("Next Steps"), text);
		assertTrue(text.contains("Keith will process the order and email you on expected delivery date."), text);
		assertTrue(text.contains("either through cash or e-transfer: keith.dang11@gmail.com"), text);
		assertTrue(text.endsWith("Cheers,\nKeith\n"), text);

		String html = findPart(message, "text/html");
		// handy for checking the design: open target/order-confirmation-preview.html in a browser
		Files.writeString(Path.of("target", "order-confirmation-preview.html"), html);
		assertTrue(html.contains("Hello Nami,"), html);
		assertTrue(html.contains("Order #" + response.orderId()), html);
		assertTrue(html.contains("77 Orange Town Rd, Toronto, ON"), html);
		assertTrue(html.contains("Please leave it at the side door."), html);
	}

	@Test
	void failedCheckoutSendsNoEmail() throws Exception {
		// missing street address -> checkout is rejected, nothing is saved, nothing is emailed
		assertThrows(Exception.class, () -> checkoutService.checkout(new CheckoutRequest(
			"Zoro", "Roronoa", "  ", "zoro@example.com", null, List.of(new CheckoutRequest.Line(1, 1, Color.RED)))));
		assertFalse(greenMail.waitForIncomingEmail(1_500, 1), "an email was sent for a failed checkout");
	}

	@Test
	void customerTextIsEscapedInHtml() {
		OrderDetails order = new OrderDetails(99, false,
			new OrderDetails.Customer("<script>alert(1)</script>", "X", "x@example.com"),
			"<b>1 Main St</b>",
			"<i>note</i>",
			List.of(),
			BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
		EmailSettings settings = new EmailSettings(true, "a@b.co", "Slow Prints", "a@b.co", "pay@b.co", null, null);

		InfoSettings info = new InfoSettings("Next <steps>", "Pay & go:", null, null);

		OrderConfirmationEmail email = OrderConfirmationEmail.from(order, settings, info);

		assertFalse(email.html().contains("<script>"), email.html());
		assertTrue(email.html().contains("&lt;script&gt;"), email.html());
		assertTrue(email.html().contains("&lt;b&gt;1 Main St&lt;/b&gt;"), email.html());
		assertTrue(email.html().contains("&lt;i&gt;note&lt;/i&gt;"), email.html());
		assertTrue(email.html().contains("Next &lt;steps&gt;"), email.html());
		assertTrue(email.html().contains("Pay &amp; go: <strong>pay@b.co</strong>"), email.html());
		assertTrue(email.text().contains("Next <steps>\nPay & go: pay@b.co\n"), email.text());
	}

	// the decoded content of the first part with this content type
	private static String findPart(Part part, String type) throws Exception {
		if (part.isMimeType(type)) {
			return part.getContent().toString().replace("\r\n", "\n");
		}
		if (part.getContent() instanceof Multipart multipart) {
			for (int i = 0; i < multipart.getCount(); i++) {
				BodyPart child = multipart.getBodyPart(i);
				String found = findPart(child, type);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

}
