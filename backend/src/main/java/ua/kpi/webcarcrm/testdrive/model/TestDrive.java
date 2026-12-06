package ua.kpi.webcarcrm.testdrive.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Test-drive booking of a car for a one-hour slot. Table {@code test_drives}.
 *
 * <p>Client, car and manager are stored as ids: they belong to other modules.</p>
 */
@Entity
@Table(name = "test_drives")
public class TestDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false, updatable = false)
    private Long clientId;

    @Column(name = "car_id", nullable = false, updatable = false)
    private Long carId;

    /** Manager who last processed the booking; null while it is PENDING. */
    @Column(name = "manager_id")
    private Long managerId;

    /** Start of the slot (dealership local time); the slot lasts one hour. */
    @Column(name = "scheduled_at", nullable = false, updatable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TestDriveStatus status = TestDriveStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected TestDrive() {
    }

    public TestDrive(Long clientId, Long carId, LocalDateTime scheduledAt) {
        this.clientId = clientId;
        this.carId = carId;
        this.scheduledAt = scheduledAt;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public Long getCarId() {
        return carId;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public TestDriveStatus getStatus() {
        return status;
    }

    public void setStatus(TestDriveStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
