package ua.kpi.webcarcrm.catalog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

import ua.kpi.webcarcrm.catalog.model.Car;
import ua.kpi.webcarcrm.catalog.model.CarStatus;

/** Data access for {@link Car}. Internal to the catalog module. */
public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {

    /** Distinct brands of cars not in the given status, alphabetically (for the brand filter). */
    @Query("select distinct c.brand from Car c where c.status <> :excluded order by c.brand")
    List<String> findBrandsExcludingStatus(CarStatus excluded);

    /**
     * Loads a car with a row lock ({@code SELECT ... FOR UPDATE}) held until the transaction ends,
     * so two concurrent purchase requests cannot both reserve the same car.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Car c where c.id = :id")
    Optional<Car> findByIdForUpdate(Long id);

    /** Row counts per status; statuses without rows are absent. */
    @Query("select c.status, count(c) from Car c group by c.status")
    List<Object[]> countGroupedByStatus();
}
