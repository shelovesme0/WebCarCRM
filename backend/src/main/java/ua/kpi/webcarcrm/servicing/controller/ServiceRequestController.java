package ua.kpi.webcarcrm.servicing.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.common.dto.Paging;
import ua.kpi.webcarcrm.security.model.AuthenticatedUser;
import ua.kpi.webcarcrm.servicing.dto.CreateServiceRequest;
import ua.kpi.webcarcrm.servicing.dto.ServiceRequestDto;
import ua.kpi.webcarcrm.servicing.dto.UpdateServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequestStatus;
import ua.kpi.webcarcrm.servicing.service.ServiceRequestService;

/** Service requests: clients submit and track them, managers assign and process them. */
@RestController
@RequestMapping("/api/service-requests")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    public ServiceRequestController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public ServiceRequestDto create(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                    @Valid @RequestBody CreateServiceRequest request) {
        return serviceRequestService.create(currentUser.id(), request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public PageResponse<ServiceRequestDto> my(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return serviceRequestService.getForClient(currentUser.id(), page, size);
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public PageResponse<ServiceRequestDto> all(@RequestParam(required = false) ServiceRequestStatus status,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return serviceRequestService.getAll(status, page, size);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ServiceRequestDto update(@PathVariable Long id,
                                    @AuthenticationPrincipal AuthenticatedUser currentUser,
                                    @RequestBody UpdateServiceRequest request) {
        return serviceRequestService.update(id, request, currentUser.id());
    }
}
