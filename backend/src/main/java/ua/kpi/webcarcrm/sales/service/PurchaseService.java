package ua.kpi.webcarcrm.sales.service;

import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.sales.dto.CreatePurchaseRequest;
import ua.kpi.webcarcrm.sales.dto.PurchaseDto;
import ua.kpi.webcarcrm.sales.model.PurchaseStatus;

import java.util.Map;

/** Public API of the sales module: purchase requests and sale completion (FR-12, FR-13). */
public interface PurchaseService {

    /**
     * Creates a purchase request and reserves the car, in one transaction.
     *
     * @param clientId the client submitting the request
     * @param request  car, payment method and contact phone
     * @return the created request with status NEW
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the car does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if the car is already RESERVED or SOLD
     */
    PurchaseDto create(Long clientId, CreatePurchaseRequest request);

    /**
     * Lists the client's own requests, newest first.
     */
    PageResponse<PurchaseDto> getForClient(Long clientId, int page, int size);

    /**
     * Lists all requests for the manager, newest first.
     *
     * @param status optional status filter; null means all
     */
    PageResponse<PurchaseDto> getAll(PurchaseStatus status, int page, int size);

    /**
     * Moves a request to a new status and updates the car accordingly, in one transaction:
     * COMPLETED marks the car SOLD, CANCELLED returns it to AVAILABLE.
     *
     * @param id        request id
     * @param newStatus target status
     * @param managerId the manager performing the action
     * @return the updated request
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the request does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if the transition is not allowed
     */
    PurchaseDto changeStatus(Long id, PurchaseStatus newStatus, Long managerId);

    /** Number of records per status, zero for statuses that have none; used by the statistics module. */
    Map<String, Long> countByStatus();
}
