package ua.kpi.webcarcrm.servicing.model;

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
 * Client's request to service a car (the client's own car, not necessarily from the catalogue).
 * Table {@code service_requests}. Client and assignee are stored as ids: they belong to the user module.
 */
@Entity
@Table(name = "service_requests")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false, updatable = false)
    private Long clientId;

    @Column(name = "car_brand", nullable = false, length = 60)
    private String carBrand;

    @Column(name = "car_model", nullable = false, length = 60)
    private String carModel;

    @Column(name = "car_year", nullable = false)
    private Integer carYear;

    @Column(length = 17)
    private String vin;

    @Column(name = "problem_description", nullable = false, columnDefinition = "text")
    private String problemDescription;

    @Column(name = "preferred_at", nullable = false)
    private LocalDateTime preferredAt;

    /** Manager responsible for the request; null until assigned. */
    @Column(name = "assignee_id")
    private Long assigneeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceRequestStatus status = ServiceRequestStatus.NEW;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected ServiceRequest() {
    }

    public ServiceRequest(Long clientId, String carBrand, String carModel, Integer carYear, String vin,
                          String problemDescription, LocalDateTime preferredAt) {
        this.clientId = clientId;
        this.carBrand = carBrand;
        this.carModel = carModel;
        this.carYear = carYear;
        this.vin = vin;
        this.problemDescription = problemDescription;
        this.preferredAt = preferredAt;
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

    public String getCarBrand() {
        return carBrand;
    }

    public String getCarModel() {
        return carModel;
    }

    public Integer getCarYear() {
        return carYear;
    }

    public String getVin() {
        return vin;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public LocalDateTime getPreferredAt() {
        return preferredAt;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public ServiceRequestStatus getStatus() {
        return status;
    }

    public void setStatus(ServiceRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
