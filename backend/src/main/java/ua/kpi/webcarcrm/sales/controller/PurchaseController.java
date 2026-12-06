package ua.kpi.webcarcrm.sales.controller;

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
import ua.kpi.webcarcrm.sales.dto.CreatePurchaseRequest;
import ua.kpi.webcarcrm.sales.dto.PurchaseDto;
import ua.kpi.webcarcrm.sales.dto.UpdatePurchaseStatusRequest;
import ua.kpi.webcarcrm.sales.model.PurchaseStatus;
import ua.kpi.webcarcrm.sales.service.PurchaseService;
import ua.kpi.webcarcrm.security.model.AuthenticatedUser;

/** Purchase requests: clients submit and track them, managers process them. */
@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public PurchaseDto create(@AuthenticationPrincipal AuthenticatedUser currentUser,
                              @Valid @RequestBody CreatePurchaseRequest request) {
        return purchaseService.create(currentUser.id(), request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public PageResponse<PurchaseDto> my(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return purchaseService.getForClient(currentUser.id(), page, size);
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public PageResponse<PurchaseDto> all(@RequestParam(required = false) PurchaseStatus status,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return purchaseService.getAll(status, page, size);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public PurchaseDto changeStatus(@PathVariable Long id,
                                    @AuthenticationPrincipal AuthenticatedUser currentUser,
                                    @Valid @RequestBody UpdatePurchaseStatusRequest request) {
        return purchaseService.changeStatus(id, request.status(), currentUser.id());
    }
}
