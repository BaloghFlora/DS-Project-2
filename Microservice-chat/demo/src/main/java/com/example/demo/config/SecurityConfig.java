package com.example.demo.config; // Adjust to match your package structure

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Disable CSRF (often causes issues with non-browser clients)
            .csrf(csrf -> csrf.disable())
            
            // 2. Enable CORS to allow your frontend (running on localhost) to connect
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 3. Allow access to the WebSocket endpoint without login
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/chat/**").permitAll() // <--- CRITICAL FIX
                .anyRequest().permitAll() // Allow everything else for simplicity in this assignment
            );
            
        return http.build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*")); // Allow all origins (dev only)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}