package ua.kpi.webcarcrm.servicing.dto;

import java.time.LocalDateTime;

import ua.kpi.webcarcrm.common.dto.PersonDto;

/**
 * Service request as shown in the client's profile and the manager's list.
 *
 * @param assignee responsible manager; null until assigned
 */
public record ServiceRequestDto(
        Long id,
        String status,
        String carBrand,
        String carModel,
        Integer carYear,
        String vin,
        String problemDescription,
        LocalDateTime preferredAt,
        LocalDateTime createdAt,
        PersonDto client,
        PersonDto assignee) {
}
