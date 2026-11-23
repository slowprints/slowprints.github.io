package com.spring.store.email;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// @EnableAsync: emails are sent on a background thread so checkout doesn't wait on the email provider
@Configuration
@EnableAsync
@EnableConfigurationProperties(EmailSettings.class)
public class EmailConfig {
}
