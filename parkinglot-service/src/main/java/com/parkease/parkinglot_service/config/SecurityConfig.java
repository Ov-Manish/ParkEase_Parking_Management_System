package com.parkease.parkinglot_service.config;

import com.parkease.parkinglot_service.security.JwtAuthenticationEntryPoint;
import com.parkease.parkinglot_service.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public Swagger API docs endpoints
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/actuator/**"
                        ).permitAll()
                        // Public driver search endpoints (City and GPS Nearby search)
                        .requestMatchers(HttpMethod.GET, "/api/v1/lots/search/**").permitAll()
                        // Public lot detail lookup for drivers
                        .requestMatchers(HttpMethod.GET, "/api/v1/lots/{lotId}").permitAll()
                        // Public lot image viewing for guests and drivers
                        .requestMatchers(HttpMethod.GET, "/api/v1/lots/*/image").permitAll()
                        // Public inter-service verification endpoints for booking-service
                        .requestMatchers(HttpMethod.GET, "/api/v1/lots/*/internal/**").permitAll()
                        // Any other action (Register, Update, Approve, Reject, Toggle) must be authenticated
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
