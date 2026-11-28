package com.omnistock.payment.client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.omnistock.payment.security.JWTUtil;

import feign.RequestInterceptor;

@Configuration
public class PaymentFeignConfig {

    @Bean
    public RequestInterceptor paymentServiceTokenInterceptor(JWTUtil jwtUtil) {
        return requestTemplate ->
                requestTemplate.header(
                        "Authorization",
                        "Bearer " + jwtUtil.generateServiceToken());
    }
}
