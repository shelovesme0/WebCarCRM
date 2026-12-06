package ua.kpi.webcarcrm.catalog.service;

import ua.kpi.webcarcrm.catalog.dto.CarDetailsDto;
import ua.kpi.webcarcrm.catalog.dto.CarSummaryDto;
import ua.kpi.webcarcrm.catalog.model.Car;
import ua.kpi.webcarcrm.catalog.model.CarPhoto;

/** Converts {@link Car} entities to DTOs so entities never leave the module. */
final class CarMapper {

    private CarMapper() {
    }

    static CarSummaryDto toSummary(Car car) {
        return new CarSummaryDto(
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getBodyType().name(),
                car.getFuelType().name(),
                car.getTransmission().name(),
                car.getMileage(),
                car.getPrice(),
                car.getStatus().name(),
                car.getMainPhotoUrl());
    }

    static CarDetailsDto toDetails(Car car) {
        return new CarDetailsDto(
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getBodyType().name(),
                car.getFuelType().name(),
                car.getTransmission().name(),
                car.getEngine(),
                car.getMileage(),
                car.getColor(),
                car.getPrice(),
                car.getDescription(),
                car.getStatus().name(),
                car.getCreatedAt(),
                car.getPhotos().stream().map(CarPhoto::getUrl).toList());
    }
}
