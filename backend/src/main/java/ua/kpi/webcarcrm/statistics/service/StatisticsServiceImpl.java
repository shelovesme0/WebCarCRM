package ua.kpi.webcarcrm.statistics.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.catalog.service.CarService;
import ua.kpi.webcarcrm.sales.service.PurchaseService;
import ua.kpi.webcarcrm.servicing.service.ServiceRequestService;
import ua.kpi.webcarcrm.statistics.dto.StatisticsDto;
import ua.kpi.webcarcrm.testdrive.service.TestDriveService;
import ua.kpi.webcarcrm.user.service.UserService;

/** Default {@link StatisticsService}. Reads only through the public services of other modules. */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final UserService userService;
    private final CarService carService;
    private final PurchaseService purchaseService;
    private final TestDriveService testDriveService;
    private final ServiceRequestService serviceRequestService;

    public StatisticsServiceImpl(UserService userService, CarService carService, PurchaseService purchaseService,
                                 TestDriveService testDriveService, ServiceRequestService serviceRequestService) {
        this.userService = userService;
        this.carService = carService;
        this.purchaseService = purchaseService;
        this.testDriveService = testDriveService;
        this.serviceRequestService = serviceRequestService;
    }

    @Override
    @Transactional(readOnly = true)
    public StatisticsDto getStatistics() {
        Map<String, Long> cars = carService.countByStatus();
        long total = cars.values().stream().mapToLong(Long::longValue).sum();
        return new StatisticsDto(
                userService.countClients(),
                total,
                cars.getOrDefault("SOLD", 0L),
                cars,
                purchaseService.countByStatus(),
                testDriveService.countByStatus(),
                serviceRequestService.countByStatus());
    }
}
