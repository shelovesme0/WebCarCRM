package ua.kpi.webcarcrm.testdrive.dto;

import jakarta.validation.constraints.NotNull;
import ua.kpi.webcarcrm.testdrive.model.TestDriveStatus;

/** Manager's decision on a booking: CONFIRMED, REJECTED, or CANCELLED (for a confirmed one). */
public record UpdateTestDriveStatusRequest(
        @NotNull(message = "Вкажіть новий статус")
        TestDriveStatus status) {
}
