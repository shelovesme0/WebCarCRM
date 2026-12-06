package ua.kpi.webcarcrm.statistics.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ua.kpi.webcarcrm.statistics.dto.StatisticsDto;
import ua.kpi.webcarcrm.statistics.service.StatisticsService;

/** Dashboard numbers for the manager. */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public StatisticsDto get() {
        return statisticsService.getStatistics();
    }
}
