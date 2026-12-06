package ua.kpi.webcarcrm.catalog.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import ua.kpi.webcarcrm.catalog.dto.CarFilter;
import ua.kpi.webcarcrm.catalog.model.Car;
import ua.kpi.webcarcrm.catalog.model.CarStatus;

/** Builds the dynamic WHERE clause of the catalogue search from a {@link CarFilter}. */
public final class CarSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private CarSpecifications() {
    }

    /**
     * @param filter      user-selected filters; null fields are ignored
     * @param includeSold whether SOLD cars may appear (managers only); the public catalogue never shows them
     */
    public static Specification<Car> matching(CarFilter filter, boolean includeSold) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!includeSold) {
                predicates.add(cb.notEqual(root.get("status"), CarStatus.SOLD));
            } else if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            // Every word of the search text must occur in the brand or the model.
            if (filter.search() != null && !filter.search().isBlank()) {
                for (String word : filter.search().trim().toLowerCase(Locale.ROOT).split("\\s+")) {
                    String pattern = "%" + escapeLike(word) + "%";
                    predicates.add(cb.or(
                            cb.like(cb.lower(root.get("brand")), pattern, LIKE_ESCAPE),
                            cb.like(cb.lower(root.get("model")), pattern, LIKE_ESCAPE)));
                }
            }
            if (filter.brand() != null && !filter.brand().isBlank()) {
                predicates.add(cb.equal(root.get("brand"), filter.brand().trim()));
            }
            if (filter.bodyType() != null) {
                predicates.add(cb.equal(root.get("bodyType"), filter.bodyType()));
            }
            if (filter.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.maxPrice()));
            }
            if (filter.year() != null) {
                predicates.add(cb.equal(root.get("year"), filter.year()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
