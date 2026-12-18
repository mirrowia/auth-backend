package ar.mirrow.auth.config;

import ar.mirrow.auth.infrastructure.security.JwtAuthenticationEntryPoint;
import ar.mirrow.auth.infrastructure.security.JwtAuthenticationFilter;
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

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                // ====================================================
                // CSRF
                // ====================================================

                .csrf(AbstractHttpConfigurer::disable)

                // ====================================================
                // SESIONES
                // ====================================================

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // ====================================================
                // MANEJO DE ERRORES
                // ====================================================

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                jwtAuthenticationEntryPoint
                        )
                )

                // ====================================================
                // AUTORIZACIÓN BÁSICA
                // ====================================================

                .authorizeHttpRequests(auth -> auth

                        // ------------------------------------------------
                        // Autenticación
                        // ------------------------------------------------

                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/session",
                                "/api/auth/password-reset/request",
                                "/api/auth/password-reset/confirm"
                        ).permitAll()

                        // ------------------------------------------------
                        // Novedades publicadas (solo lectura)
                        // ------------------------------------------------

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/release-notes"
                        ).permitAll()

                        // ------------------------------------------------
                        // Swagger
                        // ------------------------------------------------

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // ------------------------------------------------
                        // Actuator
                        // ------------------------------------------------

                        .requestMatchers(
                                "/actuator/health"
                        ).permitAll()

                        // ------------------------------------------------
                        // Todo lo demás requiere autenticación
                        // ------------------------------------------------

                        .anyRequest().authenticated()
                )

                // ====================================================
                // JWT FILTER
                // ====================================================

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}