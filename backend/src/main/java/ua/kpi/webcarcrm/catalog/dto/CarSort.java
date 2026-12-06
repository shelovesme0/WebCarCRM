package ua.kpi.webcarcrm.catalog.dto;

import org.springframework.data.domain.Sort;

/** Sort options of the catalogue ({@code sort} query parameter). */
public enum CarSort {
    NEWEST(Sort.by(Sort.Direction.DESC, "createdAt")),
    PRICE_ASC(Sort.by(Sort.Direction.ASC, "price")),
    PRICE_DESC(Sort.by(Sort.Direction.DESC, "price")),
    YEAR_DESC(Sort.by(Sort.Direction.DESC, "year")),
    YEAR_ASC(Sort.by(Sort.Direction.ASC, "year")),
    MILEAGE_ASC(Sort.by(Sort.Direction.ASC, "mileage"));

    private final Sort sort;

    CarSort(Sort sort) {
        this.sort = sort;
    }

    /** Sort with id as a tie-breaker so that pages never overlap or skip cars. */
    public Sort toSort() {
        return sort.and(Sort.by(Sort.Direction.DESC, "id"));
    }
}
