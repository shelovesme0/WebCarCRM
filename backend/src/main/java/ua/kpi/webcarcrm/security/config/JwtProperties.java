package ua.kpi.webcarcrm.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT settings bound from {@code app.jwt.*} in application.yml.
 *
 * @param secret        HMAC signing key, at least 32 bytes (env {@code JWT_SECRET})
 * @param expirationMin token lifetime in minutes (env {@code JWT_EXPIRATION_MIN})
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMin) {
}
