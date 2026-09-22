package com.omnistock.order.client;

import com.omnistock.order.security.JWTUtil;

import feign.RequestInterceptor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor(
            JWTUtil jwtUtil) {

        return requestTemplate -> {

            String token =
                    jwtUtil.generateServiceToken();

            requestTemplate.header(
                    "Authorization",
                    "Bearer " + token
            );
        };
    }
}