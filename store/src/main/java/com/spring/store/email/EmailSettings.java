package com.spring.store.email;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// app.mail.* in application.properties (SMTP server details are the standard spring.mail.* ones)
@ConfigurationProperties("app.mail")
public record EmailSettings(
		// false = don't send; log the email instead (local development, or until a provider is set up)
		@DefaultValue("false") boolean enabled,
		// sender shown to customers over SMTP; must be an address/domain verified with your email provider
		// (with the Apps Script relay, mail always comes from the Gmail account that owns the script)
		@DefaultValue("keith.dang11@proton.me") String from,
		@DefaultValue("Slow Prints") String fromName,
		// where customer replies go
		@DefaultValue("keith.dang11@proton.me") String replyTo,
		// e-transfer address printed in the "Next Steps" section
		@DefaultValue("keith.dang11@gmail.com") String paymentEmail,
		// Google Apps Script relay (docs/mail-relay): when set, emails go over HTTPS instead of SMTP
		String relayUrl,
		// shared secret the relay checks; must match the script's RELAY_SECRET property
		String relaySecret) {

	public boolean usesRelay() {
		return relayUrl != null && !relayUrl.isBlank();
	}

	// never print the relay secret
	@Override
	public String toString() {
		return "EmailSettings[enabled=" + enabled + ", from=" + from + ", relay=" + usesRelay() + "]";
	}

}
