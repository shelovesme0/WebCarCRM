package ua.kpi.webcarcrm.common.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Uniform error body returned by every API endpoint.
 *
 * @param timestamp   moment the error happened
 * @param status      HTTP status code
 * @param message     human-readable message (Ukrainian, shown in the UI)
 * @param fieldErrors validation errors keyed by request field name; empty when not applicable
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String message,
        Map<String, String> fieldErrors) {

    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(Instant.now(), status, message, Map.of());
    }

    public static ErrorResponse of(int status, String message, Map<String, String> fieldErrors) {
        return new ErrorResponse(Instant.now(), status, message, fieldErrors);
    }
}
