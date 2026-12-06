package ua.kpi.webcarcrm.testdrive.dto;

import java.time.LocalDateTime;

import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.common.dto.PersonDto;

/**
 * Test-drive booking as shown in the client's profile and the manager's list.
 *
 * @param scheduledAt start of the one-hour slot
 * @param manager     who last processed the booking; null while PENDING
 */
public record TestDriveDto(
        Long id,
        String status,
        LocalDateTime scheduledAt,
        LocalDateTime createdAt,
        CarSummaryDto car,
        PersonDto client,
        PersonDto manager) {
}
