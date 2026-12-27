package com.spring.store.discount;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DiscountSettings.class)
class DiscountConfig {
}
