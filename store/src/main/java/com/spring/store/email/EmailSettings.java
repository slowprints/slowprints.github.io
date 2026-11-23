package com.spring.store.email;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// app.mail.* in application.properties (SMTP server details are the standard spring.mail.* ones)
@ConfigurationProperties("app.mail")
public record EmailSettings(
		// false = don't send; log the email instead (local development, or until a provider is set up)
		@DefaultValue("false") boolean enabled,
		// sender shown to customers; must be an address/domain verified with your email provider
		@DefaultValue("keith.dang11@proton.me") String from,
		@DefaultValue("Slow Prints") String fromName,
		// where customer replies go
		@DefaultValue("keith.dang11@proton.me") String replyTo,
		// e-transfer address printed in the "Next Steps" section
		@DefaultValue("keith.dang11@gmail.com") String paymentEmail) {
}
