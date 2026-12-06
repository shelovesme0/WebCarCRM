package ua.kpi.webcarcrm.catalog.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Full car information for the details page. {@code photoUrls} are in gallery order. */
public record CarDetailsDto(
        Long id,
        String brand,
        String model,
        int year,
        String bodyType,
        String fuelType,
        String transmission,
        String engine,
        int mileage,
        String color,
        BigDecimal price,
        String description,
        String status,
        LocalDateTime createdAt,
        List<String> photoUrls) {
}
