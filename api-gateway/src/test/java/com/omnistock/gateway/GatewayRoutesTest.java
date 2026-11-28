package com.omnistock.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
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

    @Test
    void configuredRoutesPointToExpectedServices() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties")) {
            assertNotNull(input);
            properties.load(input);
        }

        assertEquals("lb://auth-service",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[0].uri"));
        assertEquals("lb://product-service",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[1].uri"));
        assertEquals("lb://inventory-service",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[2].uri"));
        assertEquals("lb://order-service",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[3].uri"));
        assertEquals("lb://payment-service",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[4].uri"));
    }

    @Test
    void configuredPredicatesLeaveUnknownPathsUnmatched() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties")) {
            assertNotNull(input);
            properties.load(input);
        }

        assertEquals("Path=/auth/**",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[0].predicates[0]"));
        assertEquals("Path=/products/**",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[1].predicates[0]"));
        assertEquals("Path=/inventory/**",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[2].predicates[0]"));
        assertEquals("Path=/orders/**",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[3].predicates[0]"));
        assertEquals("Path=/payments/**",
                properties.getProperty("spring.cloud.gateway.server.webmvc.routes[4].predicates[0]"));
    }

    private static class TestCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configurations() {
            return getCorsConfigurations();
        }
    }
}
