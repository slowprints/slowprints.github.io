package com.spring.store.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.spring.store.orderview.OrderDetails;
import com.spring.store.orderview.OrderViewService;

import jakarta.mail.internet.MimeMessage;

// Sends the order confirmation email.
//   AFTER_COMMIT: only once the order is really saved (a failed checkout never emails)
//   @Async: on a background thread, so the shopper isn't kept waiting on the email provider
// A failed email is logged and never undoes the order.
@Component
public class OrderConfirmationListener {

	private static final Logger log = LoggerFactory.getLogger(OrderConfirmationListener.class);

	private final OrderViewService orderViewService;
	private final EmailSettings settings;
	private final ObjectProvider<JavaMailSender> mailSender;

	public OrderConfirmationListener(OrderViewService orderViewService, EmailSettings settings,
			ObjectProvider<JavaMailSender> mailSender) {
		this.orderViewService = orderViewService;
		this.settings = settings;
		this.mailSender = mailSender;
	}

	@Async
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onOrderPlaced(OrderPlacedEvent event) {
		try {
			OrderDetails order = orderViewService.getDetails(event.orderId());
			if (order.customer().email() == null) {
				log.warn("Order #{} has no customer email; confirmation not sent", event.orderId());
				return;
			}
			OrderConfirmationEmail email = OrderConfirmationEmail.from(order, settings);

			JavaMailSender sender = mailSender.getIfAvailable();
			if (!settings.enabled() || sender == null) {
				log.info("Email sending is off (app.mail.enabled=false). Order #{} confirmation would go to {}:\n{}",
					event.orderId(), email.to(), email.text());
				return;
			}

			MimeMessage message = sender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(settings.from(), settings.fromName());
			helper.setReplyTo(settings.replyTo());
			helper.setTo(email.to());
			helper.setSubject(email.subject());
			helper.setText(email.text(), email.html()); // plain text + HTML versions
			sender.send(message);
			log.info("Order #{} confirmation sent to {}", event.orderId(), email.to());
		} catch (Exception e) {
			log.error("Order #{} confirmation email failed: {}", event.orderId(), e.getMessage(), e);
		}
	}

}
