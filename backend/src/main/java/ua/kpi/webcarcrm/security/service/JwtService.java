package ua.kpi.webcarcrm.security.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ua.kpi.webcarcrm.security.config.JwtProperties;
import ua.kpi.webcarcrm.security.model.AuthenticatedUser;

/**
 * Issues and verifies stateless JWT access tokens (HMAC-SHA signed).
 *
 * <p>The token carries the user id (subject), email and role, so protected
 * requests are authorised without a database lookup.</p>
 */
@Service
public class JwtService {

    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_ROLE = "role";

    private final SecretKey key;
    private final Duration lifetime;

    public JwtService(JwtProperties properties) {
        byte[] secret = properties.secret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) must be at least 32 bytes long");
        }
        this.key = Keys.hmacShaKeyFor(secret);
        this.lifetime = Duration.ofMinutes(properties.expirationMin());
    }

    /**
     * Creates a signed token for the given user.
     *
     * @param user the authenticated user
     * @return compact JWT string to be sent as {@code Authorization: Bearer <token>}
     */
    public String generateToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.id()))
                .claim(CLAIM_EMAIL, user.email())
                .claim(CLAIM_ROLE, user.role())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key)
                .compact();
    }

    /**
     * Verifies the signature and expiry of a token.
     *
     * @param token compact JWT string
     * @return the user stored in the token, or empty if the token is invalid or expired
     */
    public Optional<AuthenticatedUser> parseToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return Optional.of(new AuthenticatedUser(
                    Long.valueOf(claims.getSubject()),
                    claims.get(CLAIM_EMAIL, String.class),
                    claims.get(CLAIM_ROLE, String.class)));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    /** Token lifetime in seconds, returned to the client together with the token. */
    public long getLifetimeSeconds() {
        return lifetime.toSeconds();
    }
}
