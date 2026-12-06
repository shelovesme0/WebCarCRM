package ua.kpi.webcarcrm.catalog.model;

/**
 * Sales status of a car. Changed only by the sales flow:
 * a purchase request reserves the car, completion sells it, cancellation releases it.
 */
public enum CarStatus {
    AVAILABLE,
    RESERVED,
    SOLD
}
