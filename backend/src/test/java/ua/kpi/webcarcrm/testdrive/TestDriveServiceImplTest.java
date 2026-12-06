package ua.kpi.webcarcrm.testdrive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import ua.kpi.webcarcrm.catalog.dto.CarDetailsDto;
import ua.kpi.webcarcrm.catalog.service.CarService;
import ua.kpi.webcarcrm.common.exception.BadRequestException;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.testdrive.dto.CreateTestDriveRequest;
import ua.kpi.webcarcrm.testdrive.dto.SlotDto;
import ua.kpi.webcarcrm.testdrive.dto.TestDriveDto;
import ua.kpi.webcarcrm.testdrive.model.TestDrive;
import ua.kpi.webcarcrm.testdrive.model.TestDriveStatus;
import ua.kpi.webcarcrm.testdrive.repository.TestDriveRepository;
import ua.kpi.webcarcrm.testdrive.service.TestDriveServiceImpl;
import ua.kpi.webcarcrm.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class TestDriveServiceImplTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Kyiv");
    /** "Now" is Monday 2026-10-12 12:30. */
    private static final Clock CLOCK = Clock.fixed(
            LocalDateTime.of(2026, 10, 12, 12, 30).atZone(ZONE).toInstant(), ZONE);
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 12);
    private static final long CLIENT = 5L;
    private static final long CAR = 10L;

    @Mock
    private TestDriveRepository testDriveRepository;
    @Mock
    private CarService carService;
    @Mock
    private UserService userService;

    private TestDriveServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TestDriveServiceImpl(testDriveRepository, carService, userService, CLOCK);
    }

    private static CarDetailsDto car(String status) {
        return new CarDetailsDto(CAR, "Toyota", "Camry", 2021, "SEDAN", "PETROL", "AUTOMATIC", "2.5",
                1000, "Білий", null, null, status, null, List.of());
    }

    private void carIs(String status) {
        when(carService.getById(CAR, false)).thenReturn(car(status));
    }

    @Test
    void slotsAreUnavailableWhenPastOrTaken() {
        carIs("AVAILABLE");
        when(testDriveRepository.findScheduledTimes(eq(CAR), eq(TestDriveStatus.ACTIVE), any(), any()))
                .thenReturn(List.of(TODAY.atTime(15, 0)));

        List<SlotDto> slots = service.getSlots(CAR, TODAY);

        assertThat(slots).hasSize(9);
        assertThat(availability(slots, 9)).isFalse();   // already passed
        assertThat(availability(slots, 12)).isFalse();  // started at 12:00, now is 12:30
        assertThat(availability(slots, 13)).isTrue();
        assertThat(availability(slots, 15)).isFalse();  // booked
        assertThat(availability(slots, 16)).isTrue();
    }

    private static boolean availability(List<SlotDto> slots, int hour) {
        return slots.stream().filter(s -> s.startsAt().getHour() == hour).findFirst().orElseThrow().available();
    }

    @Test
    void slotsRejectPastAndTooFarDates() {
        assertThatThrownBy(() -> service.getSlots(CAR, TODAY.minusDays(1))).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.getSlots(CAR, TODAY.plusDays(31))).isInstanceOf(BadRequestException.class);
    }

    @Test
    void bookingFreeSlotCreatesPendingBooking() {
        carIs("AVAILABLE");
        LocalDateTime start = TODAY.plusDays(1).atTime(10, 0);
        when(testDriveRepository.saveAndFlush(any(TestDrive.class))).thenAnswer(call -> call.getArgument(0));

        TestDriveDto dto = service.book(CLIENT, new CreateTestDriveRequest(CAR, start));

        assertThat(dto.status()).isEqualTo("PENDING");
        assertThat(dto.scheduledAt()).isEqualTo(start);
    }

    @Test
    void bookingTakenSlotIsConflict() {
        carIs("AVAILABLE");
        LocalDateTime start = TODAY.plusDays(1).atTime(10, 0);
        when(testDriveRepository.existsByCarIdAndScheduledAtAndStatusIn(CAR, start, TestDriveStatus.ACTIVE))
                .thenReturn(true);

        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, start)))
                .isInstanceOf(ConflictException.class);
        verify(testDriveRepository, never()).saveAndFlush(any());
    }

    @Test
    void bookingLosesRaceWhenDatabaseRejectsDuplicateSlot() {
        carIs("AVAILABLE");
        LocalDateTime start = TODAY.plusDays(1).atTime(10, 0);
        when(testDriveRepository.saveAndFlush(any(TestDrive.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, start)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void clientCannotHoldTwoActiveBookingsForOneCar() {
        carIs("AVAILABLE");
        when(testDriveRepository.existsByClientIdAndCarIdAndStatusIn(CLIENT, CAR, TestDriveStatus.ACTIVE))
                .thenReturn(true);

        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, TODAY.plusDays(1).atTime(10, 0))))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void bookingReservedCarIsConflict() {
        carIs("RESERVED");

        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, TODAY.plusDays(1).atTime(10, 0))))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void bookingRejectsInvalidTimes() {
        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, TODAY.plusDays(1).atTime(10, 15))))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, TODAY.plusDays(1).atTime(20, 0))))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, TODAY.atTime(10, 0))))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.book(CLIENT, new CreateTestDriveRequest(CAR, TODAY.plusDays(40).atTime(10, 0))))
                .isInstanceOf(BadRequestException.class);
        verify(testDriveRepository, never()).saveAndFlush(any());
    }

    @Test
    void bookingForCarReservedLaterCannotBeConfirmed() {
        TestDrive booking = new TestDrive(CLIENT, CAR, TODAY.plusDays(1).atTime(10, 0));
        when(testDriveRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(booking));
        when(carService.getById(CAR, true)).thenReturn(car("RESERVED"));

        assertThatThrownBy(() -> service.changeStatus(1L, TestDriveStatus.CONFIRMED, 1L))
                .isInstanceOf(ConflictException.class);
        assertThat(booking.getStatus()).isEqualTo(TestDriveStatus.PENDING);
    }

    @Test
    void managerConfirmsPendingBooking() {
        TestDrive booking = new TestDrive(CLIENT, CAR, TODAY.plusDays(1).atTime(10, 0));
        when(testDriveRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(booking));
        when(carService.getById(CAR, true)).thenReturn(car("AVAILABLE"));
        when(testDriveRepository.saveAndFlush(booking)).thenReturn(booking);

        TestDriveDto dto = service.changeStatus(1L, TestDriveStatus.CONFIRMED, 1L);

        assertThat(dto.status()).isEqualTo("CONFIRMED");
        assertThat(booking.getManagerId()).isEqualTo(1L);
    }

    @Test
    void pastBookingCannotBeConfirmedAndRejectedCannotBeReopened() {
        TestDrive past = new TestDrive(CLIENT, CAR, TODAY.atTime(9, 0));
        when(testDriveRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(past));
        assertThatThrownBy(() -> service.changeStatus(1L, TestDriveStatus.CONFIRMED, 1L))
                .isInstanceOf(ConflictException.class);

        TestDrive rejected = new TestDrive(CLIENT, CAR, TODAY.plusDays(1).atTime(10, 0));
        rejected.setStatus(TestDriveStatus.REJECTED);
        when(testDriveRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(rejected));
        assertThatThrownBy(() -> service.changeStatus(2L, TestDriveStatus.CONFIRMED, 1L))
                .isInstanceOf(ConflictException.class);
    }
}
