package ua.kpi.webcarcrm.sales.service;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.catalog.service.CarService;
import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.common.dto.StatusCounts;
import ua.kpi.webcarcrm.common.dto.Paging;
import ua.kpi.webcarcrm.common.dto.PersonDto;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.common.exception.NotFoundException;
import ua.kpi.webcarcrm.sales.dto.CreatePurchaseRequest;
import ua.kpi.webcarcrm.sales.dto.PurchaseDto;
import ua.kpi.webcarcrm.sales.model.PurchaseRequest;
import ua.kpi.webcarcrm.sales.model.PurchaseStatus;
import ua.kpi.webcarcrm.sales.repository.PurchaseRequestRepository;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.service.UserService;

/**
 * Default {@link PurchaseService}. Car status changes go through {@link CarService},
 * user data comes from {@link UserService}; this module never touches their tables directly.
 */
@Service
public class PurchaseServiceImpl implements PurchaseService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");
    /**
     * Every open request keeps a car reserved, so one client must not be able to block
     * the whole catalogue with requests.
     */
    static final int MAX_OPEN_REQUESTS_PER_CLIENT = 2;
    private static final Set<PurchaseStatus> OPEN = EnumSet.of(PurchaseStatus.NEW, PurchaseStatus.IN_PROGRESS);

    private final PurchaseRequestRepository purchaseRepository;
    private final CarService carService;
    private final UserService userService;

    public PurchaseServiceImpl(PurchaseRequestRepository purchaseRepository,
                               CarService carService,
                               UserService userService) {
        this.purchaseRepository = purchaseRepository;
        this.carService = carService;
        this.userService = userService;
    }

    @Override
    @Transactional
    public PurchaseDto create(Long clientId, CreatePurchaseRequest request) {
        if (purchaseRepository.countByClientIdAndStatusIn(clientId, OPEN) >= MAX_OPEN_REQUESTS_PER_CLIENT) {
            throw new ConflictException("У вас уже є %d відкриті заявки на купівлю. Дочекайтеся їх опрацювання менеджером"
                    .formatted(MAX_OPEN_REQUESTS_PER_CLIENT));
        }
        // Locks the car row and fails with 409 if it is not AVAILABLE.
        carService.reserve(request.carId());

        PurchaseRequest purchase = new PurchaseRequest(
                clientId, request.carId(), request.paymentMethod(), request.contactPhone().trim());
        return toDtos(List.of(purchaseRepository.saveAndFlush(purchase))).get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PurchaseDto> getForClient(Long clientId, int page, int size) {
        return toPage(purchaseRepository.findByClientId(clientId, Paging.of(page, size, NEWEST_FIRST)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PurchaseDto> getAll(PurchaseStatus status, int page, int size) {
        var pageRequest = Paging.of(page, size, NEWEST_FIRST);
        return toPage(status == null
                ? purchaseRepository.findAll(pageRequest)
                : purchaseRepository.findByStatus(status, pageRequest));
    }

    @Override
    @Transactional
    public PurchaseDto changeStatus(Long id, PurchaseStatus newStatus, Long managerId) {
        PurchaseRequest purchase = purchaseRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Заявку на купівлю не знайдено"));

        PurchaseStatus current = purchase.getStatus();
        if (!current.canMoveTo(newStatus)) {
            throw new ConflictException("Неможливо змінити статус заявки з «%s» на «%s»"
                    .formatted(current.getLabel(), newStatus.getLabel()));
        }

        switch (newStatus) {
            case COMPLETED -> carService.markSold(purchase.getCarId());
            case CANCELLED -> carService.releaseReservation(purchase.getCarId());
            default -> {
                // IN_PROGRESS: the car stays RESERVED.
            }
        }
        purchase.setStatus(newStatus);
        purchase.setManagerId(managerId);
        return toDtos(List.of(purchaseRepository.saveAndFlush(purchase))).get(0);
    }

    private PageResponse<PurchaseDto> toPage(Page<PurchaseRequest> page) {
        return PageResponse.of(page, toDtos(page.getContent()));
    }

    /** Converts requests to DTOs, loading all referenced cars and users in two batch calls. */
    private List<PurchaseDto> toDtos(List<PurchaseRequest> purchases) {
        Set<Long> carIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        for (PurchaseRequest p : purchases) {
            carIds.add(p.getCarId());
            userIds.add(p.getClientId());
            if (p.getManagerId() != null) {
                userIds.add(p.getManagerId());
            }
        }
        Map<Long, CarSummaryDto> cars = carService.getSummaries(carIds);
        Map<Long, UserDto> users = userService.getByIds(userIds);

        return purchases.stream()
                .map(p -> new PurchaseDto(
                        p.getId(),
                        p.getStatus().name(),
                        p.getPaymentMethod().name(),
                        p.getContactPhone(),
                        p.getCreatedAt(),
                        p.getUpdatedAt(),
                        cars.get(p.getCarId()),
                        toPerson(users.get(p.getClientId())),
                        p.getManagerId() == null ? null : toPerson(users.get(p.getManagerId()))))
                .toList();
    }

    private static PersonDto toPerson(UserDto user) {
        return user == null ? null : user.toPerson();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> countByStatus() {
        return StatusCounts.of(PurchaseStatus.values(), purchaseRepository.countGroupedByStatus());
    }
}
