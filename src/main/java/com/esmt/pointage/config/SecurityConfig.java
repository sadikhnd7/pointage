package com.esmt.pointage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/**").hasRole("ADMIN" )
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/scan/*/statut").hasAnyRole("ADMIN","PROFESSEUR")
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> {})
                .formLogin(form -> form.defaultSuccessUrl("/api/etudiants", true));


        return http.build();
    }
}