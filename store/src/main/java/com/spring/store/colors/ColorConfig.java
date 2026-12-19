package com.spring.store.colors;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ColorSettings.class)
class ColorConfig {
}
