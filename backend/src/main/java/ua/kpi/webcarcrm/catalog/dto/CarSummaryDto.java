package ua.kpi.webcarcrm.catalog.dto;

import java.math.BigDecimal;

/** Car card in the catalogue list. */
public record CarSummaryDto(
        Long id,
        String brand,
        String model,
        int year,
        String bodyType,
        String fuelType,
        String transmission,
        int mileage,
        BigDecimal price,
        String status,
        String mainPhotoUrl) {
}
