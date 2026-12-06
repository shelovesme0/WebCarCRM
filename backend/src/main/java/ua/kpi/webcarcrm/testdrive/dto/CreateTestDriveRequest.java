package ua.kpi.webcarcrm.testdrive.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/**
 * Booking form (FR-9).
 *
 * @param carId       car to test
 * @param scheduledAt start of the chosen slot, e.g. {@code 2026-10-12T14:00}
 */
public record CreateTestDriveRequest(
        @NotNull(message = "Не вказано автомобіль")
        Long carId,

        @NotNull(message = "Оберіть дату та час")
        LocalDateTime scheduledAt) {
}
