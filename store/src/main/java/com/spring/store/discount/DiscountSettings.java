package com.spring.store.discount;

import org.springframework.boot.context.properties.ConfigurationProperties;

// app.discount.* in application.properties
@ConfigurationProperties("app.discount")
public record DiscountSettings(
		// how much smaller the quantity discount is for a mixture of colors (the same size of an item ordered
		// in more than one colour combination), in percent: 50 turns a 10% discount into 5%
		double mixedColorsReductionPercent) {

	public DiscountSettings {
		if (mixedColorsReductionPercent < 0 || mixedColorsReductionPercent > 100) {
			throw new IllegalArgumentException("app.discount.mixed-colors-reduction-percent must be between 0 and 100");
		}
	}

	// multiplier for a mixed line's discount percent: 50 -> 0.5
	public double mixedColorsFactor() {
		return 1 - mixedColorsReductionPercent / 100;
	}

}
