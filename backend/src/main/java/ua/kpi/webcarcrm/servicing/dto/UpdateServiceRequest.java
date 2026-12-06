package ua.kpi.webcarcrm.servicing.dto;

import ua.kpi.webcarcrm.servicing.model.ServiceRequestStatus;

/**
 * Manager's changes to a service request (FR-16). Both fields are optional, but at least one is required.
 *
 * @param assigneeId manager to make responsible for the request
 * @param status     IN_PROGRESS, DONE or REJECTED
 */
public record UpdateServiceRequest(Long assigneeId, ServiceRequestStatus status) {
}
