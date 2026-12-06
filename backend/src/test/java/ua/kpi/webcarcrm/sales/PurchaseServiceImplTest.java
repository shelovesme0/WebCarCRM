package ua.kpi.webcarcrm.sales;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.kpi.webcarcrm.catalog.service.CarService;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.common.exception.NotFoundException;
import ua.kpi.webcarcrm.sales.dto.CreatePurchaseRequest;
import ua.kpi.webcarcrm.sales.dto.PurchaseDto;
import ua.kpi.webcarcrm.sales.model.PaymentMethod;
import ua.kpi.webcarcrm.sales.model.PurchaseRequest;
import ua.kpi.webcarcrm.sales.model.PurchaseStatus;
import ua.kpi.webcarcrm.sales.repository.PurchaseRequestRepository;
import ua.kpi.webcarcrm.sales.service.PurchaseServiceImpl;
import ua.kpi.webcarcrm.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceImplTest {

    private static final long CLIENT = 5L;
    private static final long MANAGER = 1L;
    private static final long CAR = 10L;

    @Mock
    private PurchaseRequestRepository purchaseRepository;
    @Mock
    private CarService carService;
    @Mock
    private UserService userService;

    private PurchaseServiceImpl purchaseService;

    @BeforeEach
    void setUp() {
        purchaseService = new PurchaseServiceImpl(purchaseRepository, carService, userService);
    }

    private PurchaseRequest purchaseIn(PurchaseStatus status) {
        PurchaseRequest purchase = new PurchaseRequest(CLIENT, CAR, PaymentMethod.CARD, "+380501112233");
        purchase.setStatus(status);
        when(purchaseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(purchase));
        lenient().when(purchaseRepository.saveAndFlush(purchase)).thenReturn(purchase);
        return purchase;
    }

    @Test
    void createReservesTheCarAndSavesNewRequest() {
        when(purchaseRepository.saveAndFlush(any(PurchaseRequest.class))).thenAnswer(call -> call.getArgument(0));

        PurchaseDto dto = purchaseService.create(CLIENT,
                new CreatePurchaseRequest(CAR, PaymentMethod.CASH, " +380501112233 "));

        verify(carService).reserve(CAR);
        assertThat(dto.status()).isEqualTo("NEW");
        assertThat(dto.paymentMethod()).isEqualTo("CASH");
        assertThat(dto.contactPhone()).isEqualTo("+380501112233");
    }

    @Test
    void clientWithTwoOpenRequestsCannotReserveAnotherCar() {
        when(purchaseRepository.countByClientIdAndStatusIn(any(), any())).thenReturn(2L);

        assertThatThrownBy(() -> purchaseService.create(CLIENT,
                new CreatePurchaseRequest(CAR, PaymentMethod.CASH, "+380501112233")))
                .isInstanceOf(ConflictException.class);
        verify(carService, never()).reserve(any());
        verify(purchaseRepository, never()).saveAndFlush(any());
    }

    @Test
    void createFailsAndSavesNothingWhenCarIsAlreadyReserved() {
        when(carService.reserve(CAR)).thenThrow(new ConflictException("Автомобіль вже зарезервовано"));

        assertThatThrownBy(() -> purchaseService.create(CLIENT,
                new CreatePurchaseRequest(CAR, PaymentMethod.CARD, "+380501112233")))
                .isInstanceOf(ConflictException.class);
        verify(purchaseRepository, never()).saveAndFlush(any());
    }

    @Test
    void takingInWorkKeepsCarReserved() {
        purchaseIn(PurchaseStatus.NEW);

        PurchaseDto dto = purchaseService.changeStatus(1L, PurchaseStatus.IN_PROGRESS, MANAGER);

        assertThat(dto.status()).isEqualTo("IN_PROGRESS");
        verify(carService, never()).markSold(any());
        verify(carService, never()).releaseReservation(any());
    }

    @Test
    void completingMarksTheCarSold() {
        PurchaseRequest purchase = purchaseIn(PurchaseStatus.IN_PROGRESS);

        purchaseService.changeStatus(1L, PurchaseStatus.COMPLETED, MANAGER);

        verify(carService).markSold(CAR);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.COMPLETED);
        assertThat(purchase.getManagerId()).isEqualTo(MANAGER);
    }

    @Test
    void cancellingReleasesTheReservation() {
        purchaseIn(PurchaseStatus.NEW);

        purchaseService.changeStatus(1L, PurchaseStatus.CANCELLED, MANAGER);

        verify(carService).releaseReservation(CAR);
    }

    @Test
    void invalidTransitionsAreRefusedWithoutTouchingTheCar() {
        purchaseIn(PurchaseStatus.NEW);
        assertThatThrownBy(() -> purchaseService.changeStatus(1L, PurchaseStatus.COMPLETED, MANAGER))
                .isInstanceOf(ConflictException.class);

        PurchaseRequest done = new PurchaseRequest(CLIENT, CAR, PaymentMethod.CARD, "+380501112233");
        done.setStatus(PurchaseStatus.COMPLETED);
        when(purchaseRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(done));
        assertThatThrownBy(() -> purchaseService.changeStatus(2L, PurchaseStatus.CANCELLED, MANAGER))
                .isInstanceOf(ConflictException.class);

        verify(carService, never()).markSold(any());
        verify(carService, never()).releaseReservation(any());
    }

    @Test
    void changingUnknownRequestIsNotFound() {
        when(purchaseRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.changeStatus(99L, PurchaseStatus.IN_PROGRESS, MANAGER))
                .isInstanceOf(NotFoundException.class);
    }
}
