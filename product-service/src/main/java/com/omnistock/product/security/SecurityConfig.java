package com.omnistock.product.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JWTAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JWTAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                		
                		.requestMatchers(
                		        "/swagger-ui/**",
                		        "/swagger-ui.html",
                		        "/v3/api-docs/**"
                		    ).permitAll()

                        // Customers and Managers can view products
                        .requestMatchers(HttpMethod.GET, "/products/**")
                        .hasAnyRole("MANAGER", "CUSTOMER", "ORDER_SERVICE")

                        // Only Manager can create products
                        .requestMatchers(HttpMethod.POST, "/products/**")
                        .hasRole("MANAGER")

                        // Only Manager can update products
                        .requestMatchers(HttpMethod.PUT, "/products/**")
                        .hasRole("MANAGER")

                        // Only Manager can delete products
                        .requestMatchers(HttpMethod.DELETE, "/products/**")
                        .hasRole("MANAGER")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)

                .build();
    }
}