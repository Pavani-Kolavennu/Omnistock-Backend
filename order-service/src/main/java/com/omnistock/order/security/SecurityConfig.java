package com.omnistock.order.security;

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

                		.requestMatchers("/orders/internal/**")
                		.hasRole("PAYMENT_SERVICE")

                        // Only customers place orders
                        .requestMatchers(
                                HttpMethod.POST,
                                "/orders/create")
                        .hasRole("CUSTOMER")

                        // Managers and customers can view orders
                        .requestMatchers(
                                HttpMethod.GET,
                                "/orders/**")
                        .hasAnyRole("MANAGER", "CUSTOMER")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)

                .build();
    }
}