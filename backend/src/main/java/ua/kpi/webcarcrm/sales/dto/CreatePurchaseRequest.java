package ua.kpi.webcarcrm.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import ua.kpi.webcarcrm.sales.model.PaymentMethod;

/**
 * Purchase form submitted from the car page (FR-12).
 *
 * @param carId         the car to buy
 * @param paymentMethod chosen payment method
 * @param contactPhone  phone confirmed by the client for the manager to call back
 */
public record CreatePurchaseRequest(
        @NotNull(message = "Не вказано автомобіль")
        Long carId,

        @NotNull(message = "Оберіть спосіб оплати")
        PaymentMethod paymentMethod,

        @NotBlank(message = "Вкажіть контактний телефон")
        @Pattern(regexp = "^\\+?[0-9 ()\\-]{7,20}$", message = "Некоректний номер телефону")
        String contactPhone) {
}
