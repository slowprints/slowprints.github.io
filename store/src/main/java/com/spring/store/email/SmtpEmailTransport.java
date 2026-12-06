package com.spring.store.email;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import jakarta.mail.internet.MimeMessage;

// Sends over SMTP with the spring.mail.* settings (MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD...)
class SmtpEmailTransport implements EmailTransport {

	private final JavaMailSender mailSender;
	private final EmailSettings settings;

	SmtpEmailTransport(JavaMailSender mailSender, EmailSettings settings) {
		this.mailSender = mailSender;
		this.settings = settings;
	}

	@Override
	public void send(OrderConfirmationEmail email) throws Exception {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
		helper.setFrom(settings.from(), settings.fromName());
		helper.setReplyTo(settings.replyTo());
		helper.setTo(email.to());
		helper.setSubject(email.subject());
		helper.setText(email.text(), email.html()); // plain text + HTML versions
		mailSender.send(message);
	}

	@Override
	public String description() {
		return "SMTP";
	}

}
