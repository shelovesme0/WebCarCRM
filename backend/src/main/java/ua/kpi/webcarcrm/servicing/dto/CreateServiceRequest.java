package ua.kpi.webcarcrm.servicing.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Service request form (FR-15).
 *
 * @param carBrand           brand of the client's car
 * @param carModel           model of the client's car
 * @param carYear            production year
 * @param vin                optional 17-character VIN
 * @param problemDescription what is wrong with the car
 * @param preferredAt        preferred date and time of the visit
 */
public record CreateServiceRequest(
        @NotBlank(message = "Вкажіть марку автомобіля")
        @Size(max = 60, message = "Не більше 60 символів")
        String carBrand,

        @NotBlank(message = "Вкажіть модель автомобіля")
        @Size(max = 60, message = "Не більше 60 символів")
        String carModel,

        @NotNull(message = "Вкажіть рік випуску")
        @Min(value = 1950, message = "Рік випуску не може бути раніше 1950")
        Integer carYear,

        @Pattern(regexp = "^$|^[A-HJ-NPR-Za-hj-npr-z0-9]{17}$",
                message = "VIN має містити 17 латинських літер і цифр (без I, O, Q)")
        String vin,

        @NotBlank(message = "Опишіть проблему")
        @Size(max = 2000, message = "Не більше 2000 символів")
        String problemDescription,

        @NotNull(message = "Вкажіть бажаний час візиту")
        LocalDateTime preferredAt) {
}
