package com.ydrah.sec.config;

import com.ydrah.sec.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(request -> request
                        .requestMatchers(
                                "/api/v1/auth-service/**", // Allow auth routes
                                "/instances", // Allow instances route
                                "/swagger-ui/**", // Allow Swagger UI
                                "/v3/api-docs/**" // Allow Swagger docs
                        ).permitAll()
                        .anyRequest().authenticated()) // Other requests require authentication

                .sessionManagement(manager -> manager
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Stateless
                // session (no
                // cookie //
                // JWT)
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

//Cette classe est le cœur de la sécurité JWT dans ton application Spring Boot. Elle définit :
//
//Quelles routes sont publiques
//
//Que toutes les autres sont sécurisées
//
//L’usage de JWT via ton filtre personnalisé
//
//Le fait que le serveur ne stocke pas de session




//Client ----> Spring Security Filter Chain
//                  |
//v
//JwtAuthenticationFilter
//        (lit JWT, authentifie)
//                  |
//v
//UsernamePasswordAuthenticationFilter (non utilisé ici pour login)
//                  |
//v
//Controller sécurisé
