package ua.kpi.webcarcrm.catalog.service;

import java.time.Year;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.catalog.dto.CarDetailsDto;
import ua.kpi.webcarcrm.catalog.dto.CarFilter;
import ua.kpi.webcarcrm.catalog.dto.CarRequest;
import ua.kpi.webcarcrm.catalog.dto.CarSort;
import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.catalog.model.Car;
import ua.kpi.webcarcrm.catalog.model.CarStatus;
import ua.kpi.webcarcrm.catalog.repository.CarRepository;
import ua.kpi.webcarcrm.catalog.repository.CarSpecifications;
import ua.kpi.webcarcrm.common.dto.PageResponse;
import ua.kpi.webcarcrm.common.dto.StatusCounts;
import ua.kpi.webcarcrm.common.dto.Paging;
import ua.kpi.webcarcrm.common.exception.BadRequestException;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.common.exception.NotFoundException;

/** Default {@link CarService} backed by {@link CarRepository}. */
@Service
public class CarServiceImpl implements CarService {

    private static final String CAR_NOT_FOUND = "Автомобіль не знайдено";

    private final CarRepository carRepository;

    public CarServiceImpl(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CarSummaryDto> search(CarFilter filter, CarSort sort, int page, int size, boolean includeSold) {
        var pageRequest = Paging.of(page, size, sort.toSort());
        var result = carRepository.findAll(CarSpecifications.matching(filter, includeSold), pageRequest);
        return PageResponse.from(result.map(CarMapper::toSummary));
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getBrands() {
        return carRepository.findBrandsExcludingStatus(CarStatus.SOLD);
    }

    @Override
    @Transactional(readOnly = true)
    public CarDetailsDto getById(Long id, boolean includeSold) {
        Car car = findCar(id);
        if (car.getStatus() == CarStatus.SOLD && !includeSold) {
            // A sold car disappears from the public catalogue (FR-13).
            throw new NotFoundException(CAR_NOT_FOUND);
        }
        return CarMapper.toDetails(car);
    }

    @Override
    @Transactional
    public CarDetailsDto create(CarRequest request) {
        Car car = new Car();
        apply(car, request);
        return CarMapper.toDetails(carRepository.save(car));
    }

    @Override
    @Transactional
    public CarDetailsDto update(Long id, CarRequest request) {
        Car car = findCar(id);
        apply(car, request);
        return CarMapper.toDetails(carRepository.saveAndFlush(car));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Car car = findCar(id);
        try {
            carRepository.delete(car);
            carRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Неможливо видалити автомобіль: з ним пов'язані заявки клієнтів");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, CarSummaryDto> getSummaries(Collection<Long> ids) {
        return carRepository.findAllById(ids).stream()
                .map(CarMapper::toSummary)
                .collect(Collectors.toMap(CarSummaryDto::id, Function.identity()));
    }

    @Override
    @Transactional
    public CarSummaryDto reserve(Long carId) {
        Car car = findCarForUpdate(carId);
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new ConflictException(car.getStatus() == CarStatus.SOLD
                    ? "Автомобіль вже продано"
                    : "Автомобіль вже зарезервовано іншим клієнтом");
        }
        car.setStatus(CarStatus.RESERVED);
        return CarMapper.toSummary(car);
    }

    @Override
    @Transactional
    public void releaseReservation(Long carId) {
        changeReservedStatus(carId, CarStatus.AVAILABLE);
    }

    @Override
    @Transactional
    public void markSold(Long carId) {
        changeReservedStatus(carId, CarStatus.SOLD);
    }

    private void changeReservedStatus(Long carId, CarStatus newStatus) {
        Car car = findCarForUpdate(carId);
        if (car.getStatus() != CarStatus.RESERVED) {
            throw new ConflictException("Автомобіль не перебуває в резерві");
        }
        car.setStatus(newStatus);
    }

    private Car findCarForUpdate(Long id) {
        return carRepository.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));
    }

    private Car findCar(Long id) {
        return carRepository.findById(id).orElseThrow(() -> new NotFoundException(CAR_NOT_FOUND));
    }

    /** Copies validated request data into the entity. */
    private static void apply(Car car, CarRequest request) {
        int maxYear = Year.now().getValue();
        if (request.year() > maxYear) {
            throw new BadRequestException("Перевірте правильність заповнення полів",
                    Map.of("year", "Рік випуску не може бути пізніше " + maxYear));
        }
        car.setBrand(request.brand().trim());
        car.setModel(request.model().trim());
        car.setYear(request.year());
        car.setBodyType(request.bodyType());
        car.setFuelType(request.fuelType());
        car.setTransmission(request.transmission());
        car.setEngine(blankToNull(request.engine()));
        car.setMileage(request.mileage());
        car.setColor(blankToNull(request.color()));
        car.setPrice(request.price());
        car.setDescription(blankToNull(request.description()));
        car.replacePhotos(request.photoUrls() == null ? List.of()
                : request.photoUrls().stream().map(String::trim).toList());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> countByStatus() {
        return StatusCounts.of(CarStatus.values(), carRepository.countGroupedByStatus());
    }
}
