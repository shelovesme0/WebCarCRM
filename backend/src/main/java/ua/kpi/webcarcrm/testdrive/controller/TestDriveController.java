package ua.kpi.webcarcrm.testdrive.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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
import ua.kpi.webcarcrm.testdrive.dto.CreateTestDriveRequest;
import ua.kpi.webcarcrm.testdrive.dto.SlotDto;
import ua.kpi.webcarcrm.testdrive.dto.TestDriveDto;
import ua.kpi.webcarcrm.testdrive.dto.UpdateTestDriveStatusRequest;
import ua.kpi.webcarcrm.testdrive.model.TestDriveStatus;
import ua.kpi.webcarcrm.testdrive.service.TestDriveService;

/** Test drives: clients see free slots and book, managers confirm or reject. */
@RestController
@RequestMapping("/api/test-drives")
public class TestDriveController {

    private final TestDriveService testDriveService;

    public TestDriveController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @GetMapping("/slots")
    @PreAuthorize("hasRole('CLIENT')")
    public List<SlotDto> slots(@RequestParam Long carId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return testDriveService.getSlots(carId, date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public TestDriveDto book(@AuthenticationPrincipal AuthenticatedUser currentUser,
                             @Valid @RequestBody CreateTestDriveRequest request) {
        return testDriveService.book(currentUser.id(), request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public PageResponse<TestDriveDto> my(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return testDriveService.getForClient(currentUser.id(), page, size);
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public PageResponse<TestDriveDto> all(@RequestParam(required = false) TestDriveStatus status,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return testDriveService.getAll(status, page, size);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public TestDriveDto changeStatus(@PathVariable Long id,
                                     @AuthenticationPrincipal AuthenticatedUser currentUser,
                                     @Valid @RequestBody UpdateTestDriveStatusRequest request) {
        return testDriveService.changeStatus(id, request.status(), currentUser.id());
    }
}
