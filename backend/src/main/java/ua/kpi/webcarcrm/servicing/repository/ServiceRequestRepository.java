package ua.kpi.webcarcrm.servicing.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import ua.kpi.webcarcrm.servicing.model.ServiceRequest;
import ua.kpi.webcarcrm.servicing.model.ServiceRequestStatus;

/** Data access for {@link ServiceRequest}. Internal to the servicing module. */
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    Page<ServiceRequest> findByClientId(Long clientId, Pageable pageable);

    Page<ServiceRequest> findByStatus(ServiceRequestStatus status, Pageable pageable);

    /** Loads a request with a row lock so two managers cannot process it at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ServiceRequest s where s.id = :id")
    Optional<ServiceRequest> findByIdForUpdate(Long id);

    /** Row counts per status; statuses without rows are absent. */
    @Query("select s.status, count(s) from ServiceRequest s group by s.status")
    List<Object[]> countGroupedByStatus();
}
