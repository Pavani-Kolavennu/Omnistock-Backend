package com.omnistock.gateway;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

class GatewaySecurityTest {

    @Test
    void applicationProvidesWebMvcConfiguration() {
        WebMvcConfigurer configurer = new ApiGatewayApplication().corsConfigurer();

        assertNotNull(configurer);
    }
}
