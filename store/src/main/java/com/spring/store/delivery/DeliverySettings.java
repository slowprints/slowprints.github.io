package com.spring.store.delivery;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.boot.context.properties.ConfigurationProperties;

// app.delivery.* in application.properties: orders whose items cost less than freeFrom (after quantity
// discounts) pay the delivery fee; from freeFrom up, delivery is free
@ConfigurationProperties("app.delivery")
public record DeliverySettings(BigDecimal fee, BigDecimal freeFrom) {

	public DeliverySettings {
		fee = fee == null ? BigDecimal.ZERO : fee.setScale(2, RoundingMode.HALF_UP);
		freeFrom = freeFrom == null ? BigDecimal.ZERO : freeFrom.setScale(2, RoundingMode.HALF_UP);
		if (fee.signum() < 0 || freeFrom.signum() < 0) {
			throw new IllegalArgumentException("app.delivery.fee and app.delivery.free-from must not be negative");
		}
	}

	// the fee for an order whose items cost itemsTotal (after discounts)
	public BigDecimal feeFor(BigDecimal itemsTotal) {
		return itemsTotal.compareTo(freeFrom) < 0 ? fee : BigDecimal.ZERO.setScale(2);
	}

}
