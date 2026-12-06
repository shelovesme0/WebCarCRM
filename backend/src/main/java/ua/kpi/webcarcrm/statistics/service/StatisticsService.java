package ua.kpi.webcarcrm.statistics.service;

import ua.kpi.webcarcrm.statistics.dto.StatisticsDto;

/** Public API of the statistics module: aggregated numbers for the manager dashboard (FR-18). */
public interface StatisticsService {

    /** Collects the current numbers from the other modules' services. */
    StatisticsDto getStatistics();
}
