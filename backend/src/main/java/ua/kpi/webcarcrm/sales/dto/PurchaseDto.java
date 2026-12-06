package ua.kpi.webcarcrm.sales.dto;

import java.time.LocalDateTime;

import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.common.dto.PersonDto;

/**
 * Purchase request as shown in the client's profile and in the manager's list.
 *
 * @param car     the requested car (with its current status)
 * @param client  who submitted the request
 * @param manager who last processed it; null while NEW
 */
public record PurchaseDto(
        Long id,
        String status,
        String paymentMethod,
        String contactPhone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        CarSummaryDto car,
        PersonDto client,
        PersonDto manager) {
}
