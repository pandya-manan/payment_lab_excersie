package com.payment.configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable()) // disable CSRF for simplicity in demo
            .authorizeHttpRequests(auth -> auth
                // allow public access to static pages
                .requestMatchers(
                    "/register.html",
                    "/verify.html",
                    "/login.html",
                    "/dashboard.html",
                    "/upi.html",
                    "/css/**",
                    "/js/**"
                ).permitAll()
                // allow public access to auth APIs
                .requestMatchers("/api/auth/register", "/api/auth/verify", "/api/auth/login","/api/payments/**","api/notes/**").permitAll()
                // everything else requires authentication
                .anyRequest().authenticated()
            );
        return http.build();
    }
}
