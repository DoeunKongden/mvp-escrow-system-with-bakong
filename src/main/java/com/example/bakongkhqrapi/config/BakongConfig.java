package com.example.bakongkhqrapi.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class BakongConfig {

    @Value("${bakong.merchan.id}")
    private String merchantId;

    @Value("${bakong.merchant.name}")
    private String merchantName;

    @Value("${bakong.merchant.city}")
    private String merchantCity;

    @Value("${bakong.acquiring.bank}")
    private String acquiringBank;

    @Value("${bakong.account.id}")
    private String escrowAccountId;

    @Value("${bakong.openapi.base-url}")
    private String openApiBaseUrl;

    @Value("${bakong.openapi.token}")
    private String openApiToken;
}