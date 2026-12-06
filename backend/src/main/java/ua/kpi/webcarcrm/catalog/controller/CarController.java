package ua.kpi.webcarcrm.catalog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ua.kpi.webcarcrm.catalog.dto.CarDetailsDto;
import ua.kpi.webcarcrm.catalog.dto.CarFilter;
import ua.kpi.webcarcrm.catalog.dto.CarRequest;
import ua.kpi.webcarcrm.catalog.dto.CarSort;
import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.catalog.service.CarService;
import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.common.dto.Paging;
import ua.kpi.webcarcrm.security.model.AuthenticatedUser;

/**
 * Car catalogue. Reading is public (guests included); changes are for managers only.
 * Managers additionally see SOLD cars and may filter by status.
 */
@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public PageResponse<CarSummaryDto> list(@Valid @ModelAttribute CarFilter filter,
                                            @RequestParam(defaultValue = "NEWEST") CarSort sort,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size,
                                            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return carService.search(filter, sort, page, size, isManager(currentUser));
    }

    @GetMapping("/brands")
    public List<String> brands() {
        return carService.getBrands();
    }

    @GetMapping("/{id}")
    public CarDetailsDto get(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return carService.getById(id, isManager(currentUser));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    public CarDetailsDto create(@Valid @RequestBody CarRequest request) {
        return carService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public CarDetailsDto update(@PathVariable Long id, @Valid @RequestBody CarRequest request) {
        return carService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER')")
    public void delete(@PathVariable Long id) {
        carService.delete(id);
    }

    /** {@code currentUser} is null for guests (the endpoint is public). */
    private static boolean isManager(AuthenticatedUser currentUser) {
        return currentUser != null && currentUser.isManager();
    }
}
