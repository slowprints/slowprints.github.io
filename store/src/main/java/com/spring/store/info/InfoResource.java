package com.spring.store.info;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.store.discount.DiscountSettings;
import com.spring.store.email.EmailSettings;

// public store info for the website's Info page; same texts as the confirmation email
@RestController
public class InfoResource {

	// mixedColorsReductionPercent: the website prices carts with it, so it matches what checkout charges
	public record StoreInfo(String nextSteps, String payment, String paymentEmail,
			String mixedColors, double mixedColorsReductionPercent) {
	}

	private final InfoSettings info;
	private final EmailSettings emailSettings;
	private final DiscountSettings discountSettings;

	public InfoResource(InfoSettings info, EmailSettings emailSettings, DiscountSettings discountSettings) {
		this.info = info;
		this.emailSettings = emailSettings;
		this.discountSettings = discountSettings;
	}

	@GetMapping("/info")
	public StoreInfo getInfo() {
		return new StoreInfo(info.nextSteps(), info.payment(), emailSettings.paymentEmail(),
			mixedColorsText(), discountSettings.mixedColorsReductionPercent());
	}

	// app.info.mixed-colors with {reduction} = the reduction percent and {example} = what a 10% discount becomes,
	// so the note always states the reduction checkout actually applies
	String mixedColorsText() {
		String text = info.mixedColors();
		if (text == null) {
			return null;
		}
		return text.replace("{reduction}", number(discountSettings.mixedColorsReductionPercent()))
			.replace("{example}", number(10 * discountSettings.mixedColorsFactor()));
	}

	// 50.0 -> "50", 7.5 -> "7.5"
	private static String number(double value) {
		return BigDecimal.valueOf(value).setScale(2, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
	}

}
