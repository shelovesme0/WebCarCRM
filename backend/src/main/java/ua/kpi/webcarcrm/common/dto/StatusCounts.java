package ua.kpi.webcarcrm.common.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builds the per-status counters the statistics module shows. */
public final class StatusCounts {

    private StatusCounts() {
    }

    /**
     * @param statuses all values of the status enum, so statuses without records get zero
     * @param rows     {@code [status, count]} rows from a {@code GROUP BY status} query
     */
    public static Map<String, Long> of(Enum<?>[] statuses, List<Object[]> rows) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Enum<?> status : statuses) {
            counts.put(status.name(), 0L);
        }
        for (Object[] row : rows) {
            counts.put(((Enum<?>) row[0]).name(), (Long) row[1]);
        }
        return counts;
    }
}
