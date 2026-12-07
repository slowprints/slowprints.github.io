package com.spring.store.email;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

// Sends through the Google Apps Script mail relay (docs/mail-relay/Code.gs) over HTTPS.
// Used on hosts that block SMTP ports, like Render's free plan. The relay sends from the Gmail
// account that owns the script, using this app's sender name, reply-to address and message.
//
// Apps Script answers a POST with a redirect to the result; the JDK client follows it
// (as a GET, which is what Google expects), so redirects are switched on.
class RelayEmailTransport implements EmailTransport {

	static final int MIN_SECRET_LENGTH = 32;

	// what the relay script returns: {"ok":true} or {"ok":false,"error":"..."}
	record RelayResponse(boolean ok, String error) {
	}

	private final RestClient restClient;
	private final URI relayUrl;
	private final String secret;
	private final EmailSettings settings;

	RelayEmailTransport(EmailSettings settings) {
		this.settings = settings;
		this.relayUrl = validatedUrl(settings.relayUrl());
		this.secret = settings.relaySecret();
		if (secret == null || secret.length() < MIN_SECRET_LENGTH) {
			throw new IllegalStateException("MAIL_RELAY_SECRET must be at least " + MIN_SECRET_LENGTH
				+ " characters (generate one with: openssl rand -hex 32)");
		}
		HttpClient httpClient = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NORMAL)
			.connectTimeout(Duration.ofSeconds(10))
			.build();
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(Duration.ofSeconds(30)); // Apps Script can take a few seconds
		this.restClient = RestClient.builder().requestFactory(requestFactory).build();
	}

	@Override
	public void send(OrderConfirmationEmail email) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("secret", secret);
		body.put("to", email.to());
		body.put("subject", email.subject());
		body.put("text", email.text());
		body.put("html", email.html());
		body.put("fromName", settings.fromName());
		body.put("replyTo", settings.replyTo());

		RelayResponse response;
		try {
			response = restClient.post()
				.uri(relayUrl)
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.retrieve()
				.body(RelayResponse.class);
		} catch (RestClientResponseException e) {
			// Google answers with a full HTML page; log a short, useful line instead
			throw new IllegalStateException("mail relay returned HTTP " + e.getStatusCode().value()
				+ (e.getStatusCode().value() == 403 || e.getStatusCode().value() == 401
					? " (the web app's \"Who has access\" must be \"Anyone\", and the URL must end in /exec)"
					: ""));
		}

		if (response == null || !response.ok()) {
			throw new IllegalStateException("mail relay refused the email: "
				+ (response == null ? "empty response" : response.error()));
		}
	}

	@Override
	public String description() {
		return "Google Apps Script relay";
	}

	// https only (the secret travels in the request); plain http is allowed for localhost tests
	private static URI validatedUrl(String url) {
		URI uri;
		try {
			uri = URI.create(url == null ? "" : url.strip());
		} catch (IllegalArgumentException e) {
			throw new IllegalStateException("MAIL_RELAY_URL is not a valid URL");
		}
		boolean https = "https".equals(uri.getScheme());
		boolean localTest = "http".equals(uri.getScheme())
			&& ("localhost".equals(uri.getHost()) || "127.0.0.1".equals(uri.getHost()));
		if (uri.getHost() == null || !(https || localTest)) {
			throw new IllegalStateException("MAIL_RELAY_URL must be an https:// address (the Apps Script web app URL)");
		}
		return uri;
	}

}
