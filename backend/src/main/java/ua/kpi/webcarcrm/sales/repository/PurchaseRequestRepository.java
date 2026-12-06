package ua.kpi.webcarcrm.sales.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import ua.kpi.webcarcrm.sales.model.PurchaseRequest;
import ua.kpi.webcarcrm.sales.model.PurchaseStatus;

/** Data access for {@link PurchaseRequest}. Internal to the sales module. */
public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {

    Page<PurchaseRequest> findByClientId(Long clientId, Pageable pageable);

    Page<PurchaseRequest> findByStatus(PurchaseStatus status, Pageable pageable);

    /** Number of the client's requests in the given statuses (used to limit open requests). */
    long countByClientIdAndStatusIn(Long clientId, Collection<PurchaseStatus> statuses);

    /** Loads a request with a row lock so two managers cannot process it at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PurchaseRequest p where p.id = :id")
    Optional<PurchaseRequest> findByIdForUpdate(Long id);

    /** Row counts per status; statuses without rows are absent. */
    @Query("select p.status, count(p) from PurchaseRequest p group by p.status")
    List<Object[]> countGroupedByStatus();
}
