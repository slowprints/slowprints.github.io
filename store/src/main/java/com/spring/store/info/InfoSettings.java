package com.spring.store.info;

import org.springframework.boot.context.properties.ConfigurationProperties;

// app.info.* in application.properties: texts shared by the order confirmation email and the
// website's Info page (served by GET /info), so each is written in one place
@ConfigurationProperties("app.info")
public record InfoSettings(
		// what happens after an order is placed
		String nextSteps,
		// how to pay; followed by the e-transfer address (app.mail.payment-email)
		String payment) {
}
