package ar.mirrow.auth.infrastructure.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Value("${app.application-code:AUTH}")
    private String applicationCode;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // ============================================================
        // OBTENER TOKEN
        // ============================================================

        String jwt = extractToken(request);

        if (jwt == null) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            // ========================================================
            // EXTRAER INFORMACIÓN DEL JWT
            // ========================================================

            String username =
                    jwtService.extractUsername(jwt);

            if (username != null
                    && SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {

                // ====================================================
                // VALIDAR JWT
                // ====================================================

                if (jwtService.isTokenValid(jwt, username)) {

                    // =================================================
                    // ROLES
                    // =================================================

                    List<String> roles =
                            jwtService.extractRoles(
                                    jwt,
                                    applicationCode
                            );

                    List<SimpleGrantedAuthority> authorities =
                            new ArrayList<>();

                    roles.forEach(role ->
                            authorities.add(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + role
                                    )
                            )
                    );

                    // =================================================
                    // APLICACIÓN
                    // =================================================

                    if (applicationCode != null
                            && !applicationCode.isBlank()) {

                        authorities.add(
                                new SimpleGrantedAuthority(
                                        "APP_" + applicationCode
                                )
                        );
                    }

                    // =================================================
                    // CREAR AUTENTICACIÓN
                    // =================================================

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    username,
                                    null,
                                    authorities
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authentication);
                }
            }

        } catch (Exception ignored) {

            // ========================================================
            // JWT INVÁLIDO
            // ========================================================

            // Se continúa sin autenticar.
            // Spring Security decidirá posteriormente si el endpoint
            // requiere autenticación.
        }

        filterChain.doFilter(request, response);
    }

    // ================================================================
    // EXTRAER TOKEN
    // ================================================================

    private String extractToken(
            HttpServletRequest request
    ) {

        // ============================================================
        // 1. AUTHORIZATION HEADER
        // ============================================================

        String authHeader =
                request.getHeader("Authorization");

        if (authHeader != null
                && authHeader.startsWith("Bearer ")) {

            return authHeader.substring(7);
        }

        // ============================================================
        // 2. COOKIE accessToken
        // ============================================================

        Cookie[] cookies =
                request.getCookies();

        if (cookies != null) {

            for (Cookie cookie : cookies) {

                if ("accessToken".equals(
                        cookie.getName()
                )) {

                    return cookie.getValue();
                }
            }
        }

        // ============================================================
        // SIN TOKEN
        // ============================================================

        return null;
    }
}