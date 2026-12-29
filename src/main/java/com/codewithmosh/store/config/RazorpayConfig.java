package com.codewithmosh.store.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@RequiredArgsConstructor
@ConfigurationProperties(prefix = "razorpay")
@Getter
public class RazorpayConfig{
    private final String keyId;
    private final String keySecret;
    private final String webhookSecret;
}
