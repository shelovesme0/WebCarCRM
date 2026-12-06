package ua.kpi.webcarcrm.servicing.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.common.dto.StatusCounts;
import ua.kpi.webcarcrm.common.dto.Paging;
import ua.kpi.webcarcrm.common.dto.PersonDto;
import ua.kpi.webcarcrm.common.exception.BadRequestException;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.common.exception.NotFoundException;
import ua.kpi.webcarcrm.servicing.dto.CreateServiceRequest;
import ua.kpi.webcarcrm.servicing.dto.ServiceRequestDto;
import ua.kpi.webcarcrm.servicing.dto.UpdateServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequestStatus;
import ua.kpi.webcarcrm.servicing.repository.ServiceRequestRepository;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.service.UserService;

/** Default {@link ServiceRequestService}. User data comes from the user module's service. */
@Service
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");
    private static final String INVALID_FORM = "Перевірте правильність заповнення полів";
    private static final String MANAGER_ROLE = "MANAGER";
    /** Visits start on the hour from 09:00 to 17:00 and are booked at most this many days ahead. */
    static final int FIRST_VISIT_HOUR = 9;
    static final int LAST_VISIT_HOUR = 17;
    static final int BOOKING_HORIZON_DAYS = 30;

    private final ServiceRequestRepository serviceRequestRepository;
    private final UserService userService;
    private final Clock clock;

    public ServiceRequestServiceImpl(ServiceRequestRepository serviceRequestRepository,
                                     UserService userService, Clock clock) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.userService = userService;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ServiceRequestDto create(Long clientId, CreateServiceRequest request) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime visit = request.preferredAt();
        if (!visit.isAfter(now)) {
            throw new BadRequestException(INVALID_FORM,
                    Map.of("preferredAt", "Оберіть час у майбутньому"));
        }
        LocalTime time = visit.toLocalTime();
        if (time.getMinute() != 0 || time.getSecond() != 0 || time.getNano() != 0
                || time.getHour() < FIRST_VISIT_HOUR || time.getHour() > LAST_VISIT_HOUR) {
            throw new BadRequestException(INVALID_FORM,
                    Map.of("preferredAt", "Оберіть час щогодини з 09:00 до 17:00"));
        }
        if (visit.toLocalDate().isAfter(now.toLocalDate().plusDays(BOOKING_HORIZON_DAYS))) {
            throw new BadRequestException(INVALID_FORM,
                    Map.of("preferredAt", "Оберіть дату не пізніше ніж за " + BOOKING_HORIZON_DAYS + " днів"));
        }
        int maxYear = Year.now(clock).getValue();
        if (request.carYear() > maxYear) {
            throw new BadRequestException(INVALID_FORM,
                    Map.of("carYear", "Рік випуску не може бути пізніше " + maxYear));
        }
        String vin = request.vin() == null || request.vin().isBlank() ? null : request.vin().toUpperCase();
        ServiceRequest saved = serviceRequestRepository.saveAndFlush(new ServiceRequest(
                clientId, request.carBrand().trim(), request.carModel().trim(), request.carYear(), vin,
                request.problemDescription().trim(), request.preferredAt()));
        return toDtos(List.of(saved)).get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ServiceRequestDto> getForClient(Long clientId, int page, int size) {
        return toPage(serviceRequestRepository.findByClientId(clientId, Paging.of(page, size, NEWEST_FIRST)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ServiceRequestDto> getAll(ServiceRequestStatus status, int page, int size) {
        var pageRequest = Paging.of(page, size, NEWEST_FIRST);
        return toPage(status == null
                ? serviceRequestRepository.findAll(pageRequest)
                : serviceRequestRepository.findByStatus(status, pageRequest));
    }

    @Override
    @Transactional
    public ServiceRequestDto update(Long id, UpdateServiceRequest update, Long managerId) {
        if (update.assigneeId() == null && update.status() == null) {
            throw new BadRequestException(INVALID_FORM, Map.of("status", "Вкажіть відповідального або новий статус"));
        }
        ServiceRequest request = serviceRequestRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Заявку на обслуговування не знайдено"));

        ServiceRequestStatus current = request.getStatus();
        if (!current.isOpen()) {
            throw new ConflictException("Заявку вже закрито зі статусом «%s»".formatted(current.getLabel()));
        }
        if (update.status() != null && update.status() != current && !current.canMoveTo(update.status())) {
            throw new ConflictException("Неможливо змінити статус заявки з «%s» на «%s»"
                    .formatted(current.getLabel(), update.status().getLabel()));
        }

        if (update.assigneeId() != null) {
            requireManager(update.assigneeId());
            request.setAssigneeId(update.assigneeId());
        }
        if (update.status() != null && update.status() != current) {
            if (update.status() == ServiceRequestStatus.IN_PROGRESS && request.getAssigneeId() == null) {
                request.setAssigneeId(managerId);
            }
            request.setStatus(update.status());
        }
        return toDtos(List.of(serviceRequestRepository.saveAndFlush(request))).get(0);
    }

    private void requireManager(Long userId) {
        UserDto user = userService.getById(userId);
        if (!MANAGER_ROLE.equals(user.role())) {
            throw new BadRequestException(INVALID_FORM,
                    Map.of("assigneeId", "Відповідальним може бути лише менеджер"));
        }
    }

    private PageResponse<ServiceRequestDto> toPage(Page<ServiceRequest> page) {
        return PageResponse.of(page, toDtos(page.getContent()));
    }

    /** Converts requests to DTOs, loading all referenced users in one batch call. */
    private List<ServiceRequestDto> toDtos(List<ServiceRequest> requests) {
        Set<Long> userIds = new HashSet<>();
        for (ServiceRequest r : requests) {
            userIds.add(r.getClientId());
            if (r.getAssigneeId() != null) {
                userIds.add(r.getAssigneeId());
            }
        }
        Map<Long, UserDto> users = userService.getByIds(userIds);

        return requests.stream()
                .map(r -> new ServiceRequestDto(
                        r.getId(),
                        r.getStatus().name(),
                        r.getCarBrand(),
                        r.getCarModel(),
                        r.getCarYear(),
                        r.getVin(),
                        r.getProblemDescription(),
                        r.getPreferredAt(),
                        r.getCreatedAt(),
                        toPerson(users.get(r.getClientId())),
                        r.getAssigneeId() == null ? null : toPerson(users.get(r.getAssigneeId()))))
                .toList();
    }

    private static PersonDto toPerson(UserDto user) {
        return user == null ? null : user.toPerson();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> countByStatus() {
        return StatusCounts.of(ServiceRequestStatus.values(), serviceRequestRepository.countGroupedByStatus());
    }
}
