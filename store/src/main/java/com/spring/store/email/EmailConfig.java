package com.spring.store.email;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.EnableAsync;

// @EnableAsync: emails are sent on a background thread so checkout doesn't wait on the email provider
@Configuration
@EnableAsync
@EnableConfigurationProperties(EmailSettings.class)
public class EmailConfig {

	// MAIL_RELAY_URL set -> Google Apps Script relay over HTTPS; otherwise SMTP (spring.mail.*)
	@Bean
	EmailTransport emailTransport(EmailSettings settings, ObjectProvider<JavaMailSender> mailSender) {
		if (settings.usesRelay()) {
			return new RelayEmailTransport(settings);
		}
		JavaMailSender sender = mailSender.getIfAvailable();
		if (sender == null) {
			return new EmailTransport() {
				@Override
				public void send(OrderConfirmationEmail email) {
					throw new IllegalStateException("no SMTP server configured (spring.mail.host) and no MAIL_RELAY_URL");
				}

				@Override
				public String description() {
					return "none";
				}
			};
		}
		return new SmtpEmailTransport(sender, settings);
	}

}
