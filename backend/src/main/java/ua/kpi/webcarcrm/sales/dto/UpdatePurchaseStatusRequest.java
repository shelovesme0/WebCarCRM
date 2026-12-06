package ua.kpi.webcarcrm.sales.dto;

import jakarta.validation.constraints.NotNull;
import ua.kpi.webcarcrm.sales.model.PurchaseStatus;

/** Manager's action on a purchase request: IN_PROGRESS (take in work), COMPLETED or CANCELLED. */
public record UpdatePurchaseStatusRequest(
        @NotNull(message = "Вкажіть новий статус")
        PurchaseStatus status) {
}
