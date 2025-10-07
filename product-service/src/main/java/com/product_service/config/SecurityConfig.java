package com.product_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // 1. Disable CSRF for stateless REST APIs
            .csrf(AbstractHttpConfigurer::disable)
            // 2. Set session management to stateless
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 3. Configure authorization rules
            .authorizeHttpRequests(authorize -> authorize
                // Public Read Access
                .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
                
                // === TEMPORARY FIX: ALLOW ALL WRITE OPERATIONS FOR TESTING ===
                .requestMatchers(HttpMethod.POST, "/api/v1/products/**").permitAll() 
                .requestMatchers(HttpMethod.PUT, "/api/v1/products/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/v1/products/**").permitAll()
                // =============================================================
                
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // All other requests must be authenticated (This line is now redundant for CRUD but kept for structure)
                .anyRequest().authenticated()
            )

            // 4. Configure as an OAuth 2.0 Resource Server to process JWTs (kept for future)
            // Note: Since all main endpoints are permitAll(), this doesn't check for tokens yet.
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
