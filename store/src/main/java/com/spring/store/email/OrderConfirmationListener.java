package com.spring.store.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.spring.store.info.InfoSettings;
import com.spring.store.orderview.OrderDetails;
import com.spring.store.orderview.OrderViewService;

// Sends the order confirmation email.
//   AFTER_COMMIT: only once the order is really saved (a failed checkout never emails)
//   @Async: on a background thread, so the shopper isn't kept waiting on the email provider
// A failed email is logged and never undoes the order.
@Component
public class OrderConfirmationListener {

	private static final Logger log = LoggerFactory.getLogger(OrderConfirmationListener.class);

	private final OrderViewService orderViewService;
	private final EmailSettings settings;
	private final InfoSettings info;
	private final EmailTransport transport;

	public OrderConfirmationListener(OrderViewService orderViewService, EmailSettings settings,
			InfoSettings info, EmailTransport transport) {
		this.orderViewService = orderViewService;
		this.settings = settings;
		this.info = info;
		this.transport = transport;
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
			OrderConfirmationEmail email = OrderConfirmationEmail.from(order, settings, info);

			if (!settings.enabled()) {
				log.info("Email sending is off (app.mail.enabled=false). Order #{} confirmation would go to {}:\n{}",
					event.orderId(), email.to(), email.text());
				return;
			}

			transport.send(email);
			log.info("Order #{} confirmation sent to {} via {}", event.orderId(), email.to(), transport.description());
		} catch (Exception e) {
			log.error("Order #{} confirmation email failed ({}): {}", event.orderId(), transport.description(),
				e.getMessage(), e);
		}
	}

}
