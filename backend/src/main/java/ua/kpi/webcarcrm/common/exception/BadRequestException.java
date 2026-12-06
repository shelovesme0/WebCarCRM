package ua.kpi.webcarcrm.common.exception;

import java.util.Map;

/**
 * Business validation failed (checks that Bean Validation cannot express).
 * Mapped to HTTP 400; optional field errors are shown next to form fields.
 */
public class BadRequestException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public BadRequestException(String message) {
        this(message, Map.of());
    }

    public BadRequestException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
