package ua.kpi.webcarcrm.statistics.dto;

import java.util.Map;

/**
 * Dashboard numbers for the manager (FR-18). Every map has an entry for each status, zero when empty.
 *
 * @param users            number of registered clients
 * @param totalCars        number of cars in the system
 * @param soldCars         number of sold cars
 * @param carsByStatus     cars per status (AVAILABLE, RESERVED, SOLD)
 * @param purchasesByStatus purchase requests per status
 * @param testDrivesByStatus test-drive bookings per status
 * @param serviceRequestsByStatus service requests per status
 */
public record StatisticsDto(
        long users,
        long totalCars,
        long soldCars,
        Map<String, Long> carsByStatus,
        Map<String, Long> purchasesByStatus,
        Map<String, Long> testDrivesByStatus,
        Map<String, Long> serviceRequestsByStatus) {
}
