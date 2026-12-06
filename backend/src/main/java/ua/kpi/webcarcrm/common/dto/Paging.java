package ua.kpi.webcarcrm.common.dto;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Builds safe {@link PageRequest}s from raw query parameters for all list endpoints. */
public final class Paging {

    public static final int DEFAULT_SIZE = 12;
    public static final int MAX_SIZE = 100;

    private Paging() {
    }

    /**
     * Clamps page and size into valid ranges instead of failing on bad input.
     *
     * @param page zero-based page number (negative becomes 0)
     * @param size page size (clamped to 1..{@value #MAX_SIZE})
     * @param sort sort order
     */
    public static PageRequest of(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_SIZE), sort);
    }
}
