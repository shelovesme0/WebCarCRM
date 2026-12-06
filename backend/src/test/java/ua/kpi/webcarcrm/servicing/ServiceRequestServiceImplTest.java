package ua.kpi.webcarcrm.servicing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.kpi.webcarcrm.common.exception.BadRequestException;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.servicing.dto.CreateServiceRequest;
import ua.kpi.webcarcrm.servicing.dto.ServiceRequestDto;
import ua.kpi.webcarcrm.servicing.dto.UpdateServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequestStatus;
import ua.kpi.webcarcrm.servicing.repository.ServiceRequestRepository;
import ua.kpi.webcarcrm.servicing.service.ServiceRequestServiceImpl;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class ServiceRequestServiceImplTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Kyiv");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 10, 12, 12, 0);
    private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
    private static final long MANAGER = 1L;

    @Mock
    private ServiceRequestRepository repository;
    @Mock
    private UserService userService;

    private ServiceRequestServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ServiceRequestServiceImpl(repository, userService, CLOCK);
    }

    private static CreateServiceRequest form(String vin, LocalDateTime preferredAt) {
        return new CreateServiceRequest(" Audi ", "A4", 2015, vin, " Стукіт ", preferredAt);
    }

    private ServiceRequest stored(ServiceRequestStatus status) {
        ServiceRequest request = new ServiceRequest(5L, "Audi", "A4", 2015, null, "Стукіт", NOW.plusDays(1));
        request.setStatus(status);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(request));
        lenient().when(repository.saveAndFlush(request)).thenReturn(request);
        return request;
    }

    private static UserDto user(long id, String role) {
        return new UserDto(id, "Ім'я", "Прізвище", "u" + id + "@x.com", null, role, null);
    }

    @Test
    void createTrimsFieldsUppercasesVinAndStartsAsNew() {
        when(repository.saveAndFlush(any(ServiceRequest.class))).thenAnswer(call -> call.getArgument(0));

        ServiceRequestDto dto = service.create(5L, form("wauzzz8k9ba123456", NOW.plusDays(2)));

        assertThat(dto.status()).isEqualTo("NEW");
        assertThat(dto.carBrand()).isEqualTo("Audi");
        assertThat(dto.vin()).isEqualTo("WAUZZZ8K9BA123456");
        assertThat(dto.problemDescription()).isEqualTo("Стукіт");
    }

    @Test
    void createRejectsPreferredTimeInThePast() {
        assertThatThrownBy(() -> service.create(5L, form(null, NOW.minusHours(1))))
                .isInstanceOf(BadRequestException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsVisitsOutsideWorkingHoursOrTooFarAhead() {
        assertThatThrownBy(() -> service.create(5L, form(null, NOW.plusDays(1).withHour(19))))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.create(5L, form(null, NOW.plusDays(1).withMinute(30))))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.create(5L, form(null, NOW.plusDays(31))))
                .isInstanceOf(BadRequestException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void takingIntoWorkAssignsTheActingManagerWhenNobodyIsAssigned() {
        ServiceRequest request = stored(ServiceRequestStatus.NEW);

        service.update(1L, new UpdateServiceRequest(null, ServiceRequestStatus.IN_PROGRESS), MANAGER);

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.IN_PROGRESS);
        assertThat(request.getAssigneeId()).isEqualTo(MANAGER);
    }

    @Test
    void explicitAssigneeMustBeAManager() {
        stored(ServiceRequestStatus.NEW);
        when(userService.getById(7L)).thenReturn(user(7L, "CLIENT"));

        assertThatThrownBy(() -> service.update(1L, new UpdateServiceRequest(7L, null), MANAGER))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void managerCanBeAssignedWithoutChangingStatus() {
        ServiceRequest request = stored(ServiceRequestStatus.NEW);
        when(userService.getById(2L)).thenReturn(user(2L, "MANAGER"));

        service.update(1L, new UpdateServiceRequest(2L, null), MANAGER);

        assertThat(request.getAssigneeId()).isEqualTo(2L);
        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.NEW);
    }

    @Test
    void forbiddenTransitionsAndClosedRequestsAreConflicts() {
        stored(ServiceRequestStatus.NEW);
        assertThatThrownBy(() -> service.update(1L, new UpdateServiceRequest(null, ServiceRequestStatus.DONE), MANAGER))
                .isInstanceOf(ConflictException.class);

        ServiceRequest closed = new ServiceRequest(5L, "Audi", "A4", 2015, null, "x", NOW.plusDays(1));
        closed.setStatus(ServiceRequestStatus.DONE);
        when(repository.findByIdForUpdate(2L)).thenReturn(Optional.of(closed));
        assertThatThrownBy(() -> service.update(2L, new UpdateServiceRequest(null, ServiceRequestStatus.REJECTED), MANAGER))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void emptyUpdateIsRejected() {
        assertThatThrownBy(() -> service.update(1L, new UpdateServiceRequest(null, null), MANAGER))
                .isInstanceOf(BadRequestException.class);
    }
}
