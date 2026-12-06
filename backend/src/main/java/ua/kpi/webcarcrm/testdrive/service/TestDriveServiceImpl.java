package ua.kpi.webcarcrm.testdrive.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.catalog.dto.CarDetailsDto;
import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.catalog.service.CarService;
import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.common.dto.StatusCounts;
import ua.kpi.webcarcrm.common.dto.Paging;
import ua.kpi.webcarcrm.common.dto.PersonDto;
import ua.kpi.webcarcrm.common.exception.BadRequestException;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.common.exception.NotFoundException;
import ua.kpi.webcarcrm.testdrive.dto.CreateTestDriveRequest;
import ua.kpi.webcarcrm.testdrive.dto.SlotDto;
import ua.kpi.webcarcrm.testdrive.dto.TestDriveDto;
import ua.kpi.webcarcrm.testdrive.model.TestDrive;
import ua.kpi.webcarcrm.testdrive.model.TestDriveStatus;
import ua.kpi.webcarcrm.testdrive.repository.TestDriveRepository;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.service.UserService;

/** Default {@link TestDriveService}. Car and user data come from their modules' services. */
@Service
public class TestDriveServiceImpl implements TestDriveService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");
    private static final Sort NEAREST_FIRST = Sort.by(Sort.Direction.ASC, "scheduledAt", "id");
    private static final String SLOT_TAKEN = "Цей час вже зайнято, оберіть інший";
    private static final String INVALID_FORM = "Перевірте правильність заповнення полів";

    private final TestDriveRepository testDriveRepository;
    private final CarService carService;
    private final UserService userService;
    private final Clock clock;

    public TestDriveServiceImpl(TestDriveRepository testDriveRepository, CarService carService,
                                UserService userService, Clock clock) {
        this.testDriveRepository = testDriveRepository;
        this.carService = carService;
        this.userService = userService;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SlotDto> getSlots(Long carId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (!SlotSchedule.isBookableDate(date, now.toLocalDate())) {
            throw new BadRequestException(INVALID_FORM, Map.of("date", bookableDateMessage()));
        }
        requireAvailableCar(carId);

        Set<LocalDateTime> taken = new HashSet<>(testDriveRepository.findScheduledTimes(
                carId, TestDriveStatus.ACTIVE, date.atStartOfDay(), date.plusDays(1).atStartOfDay()));
        return SlotSchedule.slotsOf(date).stream()
                .map(start -> new SlotDto(start, start.isAfter(now) && !taken.contains(start)))
                .toList();
    }

    @Override
    @Transactional
    public TestDriveDto book(Long clientId, CreateTestDriveRequest request) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime start = request.scheduledAt();
        if (!SlotSchedule.isSlotStart(start)) {
            throw new BadRequestException(INVALID_FORM,
                    Map.of("scheduledAt", "Оберіть один із запропонованих слотів (щогодини з 09:00 до 17:00)"));
        }
        if (!start.isAfter(now)) {
            throw new BadRequestException(INVALID_FORM, Map.of("scheduledAt", "Цей час вже минув"));
        }
        if (!SlotSchedule.isBookableDate(start.toLocalDate(), now.toLocalDate())) {
            throw new BadRequestException(INVALID_FORM, Map.of("scheduledAt", bookableDateMessage()));
        }
        requireAvailableCar(request.carId());

        if (testDriveRepository.existsByClientIdAndCarIdAndStatusIn(
                clientId, request.carId(), TestDriveStatus.ACTIVE)) {
            throw new ConflictException("Ви вже записані на тест-драйв цього автомобіля");
        }
        if (testDriveRepository.existsByCarIdAndScheduledAtAndStatusIn(
                request.carId(), start, TestDriveStatus.ACTIVE)) {
            throw new ConflictException(SLOT_TAKEN);
        }

        try {
            TestDrive saved = testDriveRepository.saveAndFlush(new TestDrive(clientId, request.carId(), start));
            return toDtos(List.of(saved)).get(0);
        } catch (DataIntegrityViolationException ex) {
            // Another client took the slot between the check and the insert (unique index on active slots).
            throw new ConflictException(SLOT_TAKEN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TestDriveDto> getForClient(Long clientId, int page, int size) {
        return toPage(testDriveRepository.findByClientId(clientId, Paging.of(page, size, NEWEST_FIRST)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TestDriveDto> getAll(TestDriveStatus status, int page, int size) {
        var pageRequest = Paging.of(page, size, NEAREST_FIRST);
        return toPage(status == null
                ? testDriveRepository.findAll(pageRequest)
                : testDriveRepository.findByStatus(status, pageRequest));
    }

    @Override
    @Transactional
    public TestDriveDto changeStatus(Long id, TestDriveStatus newStatus, Long managerId) {
        TestDrive testDrive = testDriveRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Запис на тест-драйв не знайдено"));

        TestDriveStatus current = testDrive.getStatus();
        if (!current.canMoveTo(newStatus)) {
            throw new ConflictException("Неможливо змінити статус запису з «%s» на «%s»"
                    .formatted(current.getLabel(), newStatus.getLabel()));
        }
        if (newStatus == TestDriveStatus.CONFIRMED && !testDrive.getScheduledAt().isAfter(LocalDateTime.now(clock))) {
            throw new ConflictException("Час тест-драйву вже минув, підтвердити запис неможливо");
        }
        if (newStatus == TestDriveStatus.CONFIRMED
                && !"AVAILABLE".equals(carService.getById(testDrive.getCarId(), true).status())) {
            // The car was reserved or sold after the booking was made.
            throw new ConflictException("Автомобіль зарезервовано або продано, підтвердити тест-драйв неможливо. "
                    + "Відхиліть запис");
        }
        testDrive.setStatus(newStatus);
        testDrive.setManagerId(managerId);
        return toDtos(List.of(testDriveRepository.saveAndFlush(testDrive))).get(0);
    }

    /** Test drives are possible only for cars in the catalogue that are not reserved. */
    private void requireAvailableCar(Long carId) {
        CarDetailsDto car = carService.getById(carId, false);
        if (!"AVAILABLE".equals(car.status())) {
            throw new ConflictException("Автомобіль зарезервовано, запис на тест-драйв недоступний");
        }
    }

    private static String bookableDateMessage() {
        return "Оберіть дату від сьогодні до " + SlotSchedule.BOOKING_HORIZON_DAYS + " днів наперед";
    }

    private PageResponse<TestDriveDto> toPage(Page<TestDrive> page) {
        return PageResponse.of(page, toDtos(page.getContent()));
    }

    /** Converts bookings to DTOs, loading all referenced cars and users in two batch calls. */
    private List<TestDriveDto> toDtos(List<TestDrive> testDrives) {
        Set<Long> carIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        for (TestDrive t : testDrives) {
            carIds.add(t.getCarId());
            userIds.add(t.getClientId());
            if (t.getManagerId() != null) {
                userIds.add(t.getManagerId());
            }
        }
        Map<Long, CarSummaryDto> cars = carService.getSummaries(carIds);
        Map<Long, UserDto> users = userService.getByIds(userIds);

        return testDrives.stream()
                .map(t -> new TestDriveDto(
                        t.getId(),
                        t.getStatus().name(),
                        t.getScheduledAt(),
                        t.getCreatedAt(),
                        cars.get(t.getCarId()),
                        toPerson(users.get(t.getClientId())),
                        t.getManagerId() == null ? null : toPerson(users.get(t.getManagerId()))))
                .toList();
    }

    private static PersonDto toPerson(UserDto user) {
        return user == null ? null : user.toPerson();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> countByStatus() {
        return StatusCounts.of(TestDriveStatus.values(), testDriveRepository.countGroupedByStatus());
    }
}
