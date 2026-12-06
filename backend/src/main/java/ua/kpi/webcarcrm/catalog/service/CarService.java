package ua.kpi.webcarcrm.catalog.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import ua.kpi.webcarcrm.catalog.dto.CarDetailsDto;
import ua.kpi.webcarcrm.catalog.dto.CarFilter;
import ua.kpi.webcarcrm.catalog.dto.CarRequest;
import ua.kpi.webcarcrm.catalog.dto.CarSort;
import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.common.dto.PageResponse;

/**
 * Public API of the catalog module: browsing (FR-6), car management (FR-7)
 * and the car status changes used by the sales module (FR-12, FR-13).
 */
public interface CarService {

    /**
     * Searches the catalogue.
     *
     * @param filter      optional filters
     * @param sort        sort order
     * @param page        zero-based page number
     * @param size        page size
     * @param includeSold {@code true} for managers: SOLD cars are listed and the status filter applies
     * @return one page of car cards
     */
    PageResponse<CarSummaryDto> search(CarFilter filter, CarSort sort, int page, int size, boolean includeSold);

    /**
     * Returns the distinct brands of cars currently in the public catalogue, for the brand filter.
     */
    List<String> getBrands();

    /**
     * Returns full car details.
     *
     * @param id          car id
     * @param includeSold whether a SOLD car may be returned (managers only)
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the car does not exist or is hidden
     */
    CarDetailsDto getById(Long id, boolean includeSold);

    /**
     * Adds a new car with status AVAILABLE.
     *
     * @param request car data
     * @return the created car
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if the year is in the future
     */
    CarDetailsDto create(CarRequest request);

    /**
     * Updates car data and replaces its photos. The status is not changed.
     *
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException   if the car does not exist
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if the year is in the future
     */
    CarDetailsDto update(Long id, CarRequest request);

    /**
     * Deletes a car together with its photos.
     *
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the car does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if requests (purchase, test drive) refer to the car
     */
    void delete(Long id);

    /**
     * Returns car cards for the given ids, SOLD cars included. Used by other modules
     * to show which car a request refers to. Unknown ids are skipped.
     *
     * @param ids car ids
     * @return cards keyed by car id
     */
    Map<Long, CarSummaryDto> getSummaries(Collection<Long> ids);

    /**
     * Reserves an AVAILABLE car for a purchase request (AVAILABLE -> RESERVED).
     * Must be called inside the caller's transaction; the car row stays locked until it commits.
     *
     * @param carId car id
     * @return the reserved car
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the car does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if the car is already RESERVED or SOLD
     */
    CarSummaryDto reserve(Long carId);

    /**
     * Returns a reserved car to the catalogue after a purchase request is cancelled (RESERVED -> AVAILABLE).
     *
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the car does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if the car is not RESERVED
     */
    void releaseReservation(Long carId);

    /**
     * Marks a reserved car as sold after the sale is completed (RESERVED -> SOLD).
     * The car then disappears from the public catalogue.
     *
     * @throws ua.kpi.webcarcrm.common.exception.NotFoundException if the car does not exist
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException if the car is not RESERVED
     */
    void markSold(Long carId);

    /** Number of records per status, zero for statuses that have none; used by the statistics module. */
    Map<String, Long> countByStatus();
}
