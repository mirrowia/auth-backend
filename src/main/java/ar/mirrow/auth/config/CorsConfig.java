package ar.mirrow.auth.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {


    private final CorsProperties corsProperties;

    public CorsConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOriginPatterns(
                corsProperties.allowedOrigins()
        );

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "*"
        ));

        configuration.setAllowCredentials(true);

        // Novedades publicadas: endpoint público de solo lectura.
        // Cualquier origen, sin cookies.
        CorsConfiguration releaseNotes =
                new CorsConfiguration();

        releaseNotes.setAllowedOriginPatterns(List.of("*"));
        releaseNotes.setAllowedMethods(List.of("GET", "OPTIONS"));
        releaseNotes.setAllowedHeaders(List.of("*"));
        releaseNotes.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        // Se registra antes que "/**": gana la primera configuración que coincide.
        source.registerCorsConfiguration(
                "/api/release-notes",
                releaseNotes
        );

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}