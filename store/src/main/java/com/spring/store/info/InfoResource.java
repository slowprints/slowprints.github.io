package com.spring.store.info;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.store.delivery.DeliverySettings;
import com.spring.store.discount.DiscountSettings;
import com.spring.store.email.EmailSettings;

// public store info for the website's Info page; same texts as the confirmation email
@RestController
public class InfoResource {

	// mixedColorsReductionPercent, deliveryFee, freeDeliveryFrom: the website prices carts with them,
	// so the cart matches what checkout charges
	public record StoreInfo(String nextSteps, String payment, String paymentEmail,
			String mixedColors, double mixedColorsReductionPercent,
			String delivery, BigDecimal deliveryFee, BigDecimal freeDeliveryFrom) {
	}

	private final InfoSettings info;
	private final EmailSettings emailSettings;
	private final DiscountSettings discountSettings;
	private final DeliverySettings deliverySettings;

	public InfoResource(InfoSettings info, EmailSettings emailSettings, DiscountSettings discountSettings,
			DeliverySettings deliverySettings) {
		this.deliverySettings = deliverySettings;
		this.info = info;
		this.emailSettings = emailSettings;
		this.discountSettings = discountSettings;
	}

	@GetMapping("/info")
	public StoreInfo getInfo() {
		return new StoreInfo(info.nextSteps(), info.payment(), emailSettings.paymentEmail(),
			mixedColorsText(), discountSettings.mixedColorsReductionPercent(),
			deliveryText(), deliverySettings.fee(), deliverySettings.freeFrom());
	}

	// app.info.delivery with {fee} and {freeFrom} as money ("$3", "$30", "$2.50"), so it matches what checkout charges
	String deliveryText() {
		String text = info.delivery();
		if (text == null || deliverySettings.fee().signum() == 0) {
			return null; // no fee: nothing to say
		}
		return text.replace("{fee}", money(deliverySettings.fee()))
			.replace("{freeFrom}", money(deliverySettings.freeFrom()));
	}

	// 3.00 -> "$3", 2.50 -> "$2.50"
	private static String money(BigDecimal value) {
		return "$" + (value.stripTrailingZeros().scale() <= 0 ? value.setScale(0).toPlainString()
			: value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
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
