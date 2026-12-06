package ua.kpi.webcarcrm.security.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Limits on login and registration attempts, bound from {@code app.rate-limit.*}.
 *
 * @param loginPerIpPerMinute      login attempts from one IP address per minute
 * @param loginPerEmailPer15Min    login attempts for one email per 15 minutes (stops password guessing
 *                                 for one account even from many addresses)
 * @param registerPerIpPerHour     registrations from one IP address per hour
 */
@ConfigurationProperties(prefix = "app.rate-limit")
public record RateLimitProperties(int loginPerIpPerMinute, int loginPerEmailPer15Min, int registerPerIpPerHour) {
}
