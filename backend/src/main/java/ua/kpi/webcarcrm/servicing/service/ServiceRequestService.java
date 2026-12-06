package ua.kpi.webcarcrm.servicing.service;

import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.servicing.dto.CreateServiceRequest;
import ua.kpi.webcarcrm.servicing.dto.ServiceRequestDto;
import ua.kpi.webcarcrm.servicing.dto.UpdateServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequestStatus;

import java.util.Map;

/** Public API of the servicing module: client requests (FR-15) and their processing (FR-16). */
public interface ServiceRequestService {

    /**
     * Creates a service request with status NEW.
     *
     * @param clientId the client
     * @param request  form data
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if the preferred time is not in the future
     */
    ServiceRequestDto create(Long clientId, CreateServiceRequest request);

    /** Lists the client's own requests, newest first. */
    PageResponse<ServiceRequestDto> getForClient(Long clientId, int page, int size);

    /**
     * Lists all requests for the manager, newest first.
     *
     * @param status optional status filter; null means all
     */
    PageResponse<ServiceRequestDto> getAll(ServiceRequestStatus status, int page, int size);

    /**
     * Assigns a responsible manager and/or changes the status. Taking a request into work without an
     * assignee makes the acting manager responsible.
     *
     * @param id        request id
     * @param update    new assignee and/or status
     * @param managerId the manager performing the action
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if nothing is changed or the assignee is not a manager
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException   if the request or the assignee does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException   if the status transition is not allowed
     *                                                               or the request is already closed
     */
    ServiceRequestDto update(Long id, UpdateServiceRequest update, Long managerId);

    /** Number of records per status, zero for statuses that have none; used by the statistics module. */
    Map<String, Long> countByStatus();
}
