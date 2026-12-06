package ua.kpi.webcarcrm.common.exception;

/** Too many attempts from one address or for one account (login, registration). Mapped to HTTP 429. */
public class TooManyRequestsException extends RuntimeException {

    public TooManyRequestsException(String message) {
        super(message);
    }
}
