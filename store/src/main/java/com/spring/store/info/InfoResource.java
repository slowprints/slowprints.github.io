package com.spring.store.info;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.store.email.EmailSettings;

// public store info for the website's Info page; same texts as the confirmation email
@RestController
public class InfoResource {

	public record StoreInfo(String nextSteps, String payment, String paymentEmail) {
	}

	private final InfoSettings info;
	private final EmailSettings emailSettings;

	public InfoResource(InfoSettings info, EmailSettings emailSettings) {
		this.info = info;
		this.emailSettings = emailSettings;
	}

	@GetMapping("/info")
	public StoreInfo getInfo() {
		return new StoreInfo(info.nextSteps(), info.payment(), emailSettings.paymentEmail());
	}

}
