package ua.kpi.webcarcrm.testdrive.model;

import java.util.Set;

/**
 * Lifecycle of a test-drive booking.
 *
 * <pre>
 * PENDING ──► CONFIRMED ──► CANCELLED
 *    │
 *    └──────► REJECTED
 * </pre>
 * PENDING and CONFIRMED bookings occupy their slot; REJECTED and CANCELLED free it.
 */
public enum TestDriveStatus {
    PENDING("Очікує підтвердження"),
    CONFIRMED("Підтверджено"),
    REJECTED("Відхилено"),
    CANCELLED("Скасовано");

    /** Statuses that keep the time slot occupied. */
    public static final Set<TestDriveStatus> ACTIVE = Set.of(PENDING, CONFIRMED);

    private final String label;

    TestDriveStatus(String label) {
        this.label = label;
    }

    /** Ukrainian name, used in error messages. */
    public String getLabel() {
        return label;
    }

    /** Whether a booking in this status may be moved to {@code target} by a manager. */
    public boolean canMoveTo(TestDriveStatus target) {
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == REJECTED;
            case CONFIRMED -> target == CANCELLED;
            case REJECTED, CANCELLED -> false;
        };
    }
}
