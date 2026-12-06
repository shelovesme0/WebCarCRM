package ua.kpi.webcarcrm.sales.model;

import java.util.Set;

/**
 * Lifecycle of a purchase request.
 *
 * <pre>
 * NEW ──► IN_PROGRESS ──► COMPLETED
 *  │           │
 *  └───────────┴────────► CANCELLED
 * </pre>
 * COMPLETED and CANCELLED are final.
 */
public enum PurchaseStatus {
    NEW("Нова"),
    IN_PROGRESS("В роботі"),
    COMPLETED("Завершена"),
    CANCELLED("Скасована");

    private final String label;

    PurchaseStatus(String label) {
        this.label = label;
    }

    /** Ukrainian name, used in error messages. */
    public String getLabel() {
        return label;
    }

    /** Whether a request in this status may be moved to {@code target}. */
    public boolean canMoveTo(PurchaseStatus target) {
        return switch (this) {
            case NEW -> Set.of(IN_PROGRESS, CANCELLED).contains(target);
            case IN_PROGRESS -> Set.of(COMPLETED, CANCELLED).contains(target);
            case COMPLETED, CANCELLED -> false;
        };
    }
}
