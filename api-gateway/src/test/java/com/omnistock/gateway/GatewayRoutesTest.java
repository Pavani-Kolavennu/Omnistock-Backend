package com.omnistock.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

class GatewayRoutesTest {

    @Test
    void corsConfigurationAllowsFrontendOriginAndConfiguredMethods() {
        WebMvcConfigurer configurer = new ApiGatewayApplication().corsConfigurer();
        TestCorsRegistry registry = new TestCorsRegistry();

        configurer.addCorsMappings(registry);

        assertEquals("http://localhost:5173", registry.configurations().get("/**")
                .getAllowedOrigins().get(0));
        assertEquals(5, registry.configurations().get("/**").getAllowedMethods().size());
    }

    private static class TestCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configurations() {
            return getCorsConfigurations();
        }
    }
}
