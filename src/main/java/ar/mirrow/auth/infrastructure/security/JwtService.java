package ar.mirrow.auth.infrastructure.security;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expiration;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        this.expiration = expiration;
    }

    // ============================================================
    // GENERAR ACCESS TOKEN MULTI-APLICACIÓN
    // ============================================================

    public String generateToken(
            String username,
            List<UserApplicationRoleResponse> applications
    ) {

        Date issuedAt = new Date();

        Date expirationDate =
                new Date(
                        issuedAt.getTime() + expiration
                );

        List<String> audiences =
                applications.stream()
                        .map(
                                UserApplicationRoleResponse::applicationCode
                        )
                        .distinct()
                        .toList();

        List<Map<String, String>> applicationRoles =
                applications.stream()
                        .map(application ->
                                Map.of(
                                        "applicationCode",
                                        application.applicationCode(),

                                        "roleName",
                                        application.roleName()
                                )
                        )
                        .toList();

        JwtBuilder builder = Jwts.builder()
                // Usuario
                .subject(username);

        // Aplicaciones permitidas
        var audienceCollection = builder.audience();

        audiences.forEach(audienceCollection::add);

        audienceCollection.and();

        return builder

                // Roles por aplicación
                .claim(
                        "applications",
                        applicationRoles
                )

                // Fechas
                .issuedAt(issuedAt)
                .expiration(expirationDate)

                // Firma
                .signWith(secretKey)

                .compact();
    }

    // ============================================================
    // EXTRAER USUARIO
    // ============================================================

    public String extractUsername(String token) {

        return extractAllClaims(token)
                .getSubject();
    }

    // ============================================================
    // EXTRAER APLICACIONES
    // ============================================================

    public List<String> extractApplications(String token) {

        return extractAllClaims(token)
                .getAudience()
                .stream()
                .toList();
    }

    // ============================================================
    // EXTRACCION DE ROLES
    // ============================================================

    public List<String> extractRoles(
            String token,
            String applicationCode
    ) {

        Claims claims = extractAllClaims(token);

        Object applications =
                claims.get("applications");

        if (!(applications instanceof List<?> list)) {
            return List.of();
        }

        return list.stream()
                .filter(item -> item instanceof Map<?, ?>)
                .map(item -> (Map<?, ?>) item)
                .filter(application ->
                        applicationCode.equals(
                                String.valueOf(
                                        application.get("applicationCode")
                                )
                        )
                )
                .map(application ->
                        application.get("roleName")
                )
                .filter(Objects::nonNull)
                .map(Object::toString)
                .toList();
    }

    // ============================================================
    // COMPATIBILIDAD
    // ============================================================

    public String extractApplication(String token) {

        return extractApplications(token)
                .stream()
                .findFirst()
                .orElse(null);
    }

    // ============================================================
    // VALIDAR USUARIO
    // ============================================================

    public boolean isTokenValid(
            String token,
            String username
    ) {

        String tokenUsername =
                extractUsername(token);

        return tokenUsername.equals(username)
                && !isTokenExpired(token);
    }

    // ============================================================
    // VALIDAR APLICACIÓN
    // ============================================================

    public boolean isTokenAudienceValid(
            String token,
            String expectedApplication
    ) {

        return extractApplications(token)
                .contains(expectedApplication);
    }

    // ============================================================
    // EXPIRACIÓN
    // ============================================================

    private boolean isTokenExpired(String token) {

        return extractAllClaims(token)
                .getExpiration()
                .before(new Date());
    }

    // ============================================================
    // CLAIMS
    // ============================================================

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}