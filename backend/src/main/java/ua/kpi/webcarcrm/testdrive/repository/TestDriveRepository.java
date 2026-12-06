package ua.kpi.webcarcrm.testdrive.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import ua.kpi.webcarcrm.testdrive.model.TestDrive;
import ua.kpi.webcarcrm.testdrive.model.TestDriveStatus;

/** Data access for {@link TestDrive}. Internal to the testdrive module. */
public interface TestDriveRepository extends JpaRepository<TestDrive, Long> {

    Page<TestDrive> findByClientId(Long clientId, Pageable pageable);

    Page<TestDrive> findByStatus(TestDriveStatus status, Pageable pageable);

    /** Start times of bookings in the given statuses for one car within [from, to). */
    @Query("""
            select t.scheduledAt from TestDrive t
            where t.carId = :carId and t.status in :statuses
              and t.scheduledAt >= :from and t.scheduledAt < :to
            """)
    List<LocalDateTime> findScheduledTimes(Long carId, Collection<TestDriveStatus> statuses,
                                           LocalDateTime from, LocalDateTime to);

    boolean existsByCarIdAndScheduledAtAndStatusIn(Long carId, LocalDateTime scheduledAt,
                                                   Collection<TestDriveStatus> statuses);

    boolean existsByClientIdAndCarIdAndStatusIn(Long clientId, Long carId, Collection<TestDriveStatus> statuses);

    /** Loads a booking with a row lock so two managers cannot process it at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TestDrive t where t.id = :id")
    Optional<TestDrive> findByIdForUpdate(Long id);

    /** Row counts per status; statuses without rows are absent. */
    @Query("select t.status, count(t) from TestDrive t group by t.status")
    List<Object[]> countGroupedByStatus();
}
