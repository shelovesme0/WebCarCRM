package ua.kpi.webcarcrm.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * CORS settings bound from {@code app.cors.*}.
 *
 * @param origin frontend origin(s) allowed to call the API, comma-separated (env {@code CORS_ORIGIN})
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(String origin) {
}
