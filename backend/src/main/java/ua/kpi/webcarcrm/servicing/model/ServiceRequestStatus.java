package ua.kpi.webcarcrm.servicing.model;

/**
 * Lifecycle of a service request.
 *
 * <pre>
 * NEW ──► IN_PROGRESS ──► DONE
 *  │          │
 *  └──────────┴───────► REJECTED
 * </pre>
 */
public enum ServiceRequestStatus {
    NEW("Нова"),
    IN_PROGRESS("В роботі"),
    DONE("Виконано"),
    REJECTED("Відхилено");

    private final String label;

    ServiceRequestStatus(String label) {
        this.label = label;
    }

    /** Ukrainian name, used in error messages. */
    public String getLabel() {
        return label;
    }

    /** Whether a request in this status may be moved to {@code target} by a manager. */
    public boolean canMoveTo(ServiceRequestStatus target) {
        return switch (this) {
            case NEW -> target == IN_PROGRESS || target == REJECTED;
            case IN_PROGRESS -> target == DONE || target == REJECTED;
            case DONE, REJECTED -> false;
        };
    }

    /** Whether the request is still being handled, so a responsible person may be (re)assigned. */
    public boolean isOpen() {
        return this == NEW || this == IN_PROGRESS;
    }
}
