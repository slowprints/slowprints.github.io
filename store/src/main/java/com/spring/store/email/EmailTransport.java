package com.spring.store.email;

// How a finished email leaves the app. Picked in EmailConfig:
//   RelayEmailTransport - HTTPS to the Google Apps Script relay (works on hosts that block SMTP ports)
//   SmtpEmailTransport  - classic SMTP (Gmail, SendGrid, Resend...)
public interface EmailTransport {

	void send(OrderConfirmationEmail email) throws Exception;

	// short description for logs, e.g. "Google Apps Script relay"; never includes secrets
	String description();

}
