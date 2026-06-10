package com.example.customerapi.config;

import com.example.customerapi.security.KeycloakJwtTokenConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration // Marks this class as a Spring configuration class.
@EnableWebSecurity // Enables Spring Security for the application.
@EnableMethodSecurity // Enables method-level security, for example @PreAuthorize.
public class SecurityConfig {

    private final KeycloakJwtTokenConverter jwtTokenConverter;

    public SecurityConfig(KeycloakJwtTokenConverter jwtTokenConverter) {
        // Custom converter maps Keycloak roles from JWT to Spring Security authorities.
        this.jwtTokenConverter = jwtTokenConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF is disabled because this is a stateless REST API using JWT tokens,
                // not a browser session based application.
                .csrf(csrf -> csrf.disable())

                // No server-side session is created.
                // Each request must contain a valid JWT token.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // Reader and admin users can call GET customer endpoints.
                        .requestMatchers(HttpMethod.GET, "/api/customers/**")
                        .hasAnyRole("customer-reader", "customer-admin")

                        // All non-GET customer endpoints require admin role.
                        .requestMatchers("/api/customers/**")
                        .hasRole("customer-admin")

                        // H2 Console is allowed for local development/demo purposes.
                        .requestMatchers("/h2-console/**")
                        .permitAll()

                        // Every other request requires authentication.
                        .anyRequest().authenticated()
                )

                // Required for H2 Console because it runs inside an iframe.
                // Not needed in production.
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

                // Configures the app as an OAuth2 Resource Server.
                // The JWT is validated and converted into an authenticated principal.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtTokenConverter))
                );

        // Builds and returns the Spring Security filter chain.
        return http.build();
    }
}