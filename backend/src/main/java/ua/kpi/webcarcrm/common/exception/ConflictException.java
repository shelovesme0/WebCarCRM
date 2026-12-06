package ua.kpi.webcarcrm.common.exception;

/** Operation conflicts with the current state (duplicate email, reserved car, taken slot). Mapped to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
