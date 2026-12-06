package ua.kpi.webcarcrm.testdrive.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.testdrive.dto.CreateTestDriveRequest;
import ua.kpi.webcarcrm.testdrive.dto.SlotDto;
import ua.kpi.webcarcrm.testdrive.dto.TestDriveDto;
import ua.kpi.webcarcrm.testdrive.model.TestDriveStatus;

/** Public API of the testdrive module: slot availability, booking (FR-9) and processing (FR-10). */
public interface TestDriveService {

    /**
     * Returns all slots of a day for a car with their availability. A slot is available when it
     * starts in the future and no PENDING or CONFIRMED booking exists for that car and time.
     *
     * @param carId car id; the car must be AVAILABLE
     * @param date  day, from today up to 30 days ahead
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if the date is in the past or too far ahead
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException   if the car does not exist or is sold
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException   if the car is reserved
     */
    List<SlotDto> getSlots(Long carId, LocalDate date);

    /**
     * Books a slot. Checks that the time is a valid future slot, the car is AVAILABLE,
     * the slot is free and the client has no other active booking for this car.
     *
     * @param clientId the client
     * @param request  car and slot start
     * @return the booking with status PENDING
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if the time is not a valid future slot
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException   if the car does not exist or is sold
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException   if the car is reserved or the slot is taken
     */
    TestDriveDto book(Long clientId, CreateTestDriveRequest request);

    /** Lists the client's own bookings, newest first. */
    PageResponse<TestDriveDto> getForClient(Long clientId, int page, int size);

    /**
     * Lists all bookings for the manager, nearest date first.
     *
     * @param status optional status filter; null means all
     */
    PageResponse<TestDriveDto> getAll(TestDriveStatus status, int page, int size);

    /**
     * Confirms, rejects or cancels a booking.
     *
     * @param id        booking id
     * @param newStatus CONFIRMED or REJECTED for a PENDING booking; CANCELLED for a CONFIRMED one
     * @param managerId the manager performing the action
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the booking does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if the transition is not allowed
     *                                                             or a past booking is being confirmed
     */
    TestDriveDto changeStatus(Long id, TestDriveStatus newStatus, Long managerId);

    /** Number of records per status, zero for statuses that have none; used by the statistics module. */
    Map<String, Long> countByStatus();
}
