package ua.kpi.webcarcrm.catalog.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ua.kpi.webcarcrm.catalog.model.BodyType;
import ua.kpi.webcarcrm.catalog.model.CarStatus;

/**
 * Catalogue filters taken from query parameters of {@code GET /api/cars}. All fields are optional.
 *
 * @param search   free text matched against brand and model
 * @param brand    exact brand
 * @param bodyType body type
 * @param minPrice minimum price, inclusive
 * @param maxPrice maximum price, inclusive
 * @param year     model year
 * @param status   status filter; honoured for managers only
 */
public record CarFilter(
        @Size(max = 100, message = "Пошуковий запит задовгий")
        String search,
        String brand,
        BodyType bodyType,
        @PositiveOrZero(message = "Ціна не може бути від'ємною")
        BigDecimal minPrice,
        @PositiveOrZero(message = "Ціна не може бути від'ємною")
        BigDecimal maxPrice,
        Integer year,
        CarStatus status) {
}
