package ua.kpi.webcarcrm.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ua.kpi.webcarcrm.catalog.model.BodyType;
import ua.kpi.webcarcrm.catalog.model.FuelType;
import ua.kpi.webcarcrm.catalog.model.Transmission;

/**
 * Car data entered by a manager when adding or editing a car (FR-7).
 * Status is not part of it: it is changed only by the sales flow.
 */
public record CarRequest(
        @NotBlank(message = "Вкажіть марку")
        @Size(max = 60, message = "Марка має бути не довше 60 символів")
        String brand,

        @NotBlank(message = "Вкажіть модель")
        @Size(max = 60, message = "Модель має бути не довше 60 символів")
        String model,

        @NotNull(message = "Вкажіть рік випуску")
        @Min(value = 1950, message = "Рік випуску не може бути раніше 1950")
        Integer year,

        @NotNull(message = "Вкажіть тип кузова")
        BodyType bodyType,

        @NotNull(message = "Вкажіть тип пального")
        FuelType fuelType,

        @NotNull(message = "Вкажіть коробку передач")
        Transmission transmission,

        @Size(max = 60, message = "Опис двигуна має бути не довше 60 символів")
        String engine,

        @NotNull(message = "Вкажіть пробіг")
        @PositiveOrZero(message = "Пробіг не може бути від'ємним")
        @Max(value = 2_000_000, message = "Пробіг занадто великий")
        Integer mileage,

        @Size(max = 40, message = "Колір має бути не довше 40 символів")
        String color,

        @NotNull(message = "Вкажіть ціну")
        @DecimalMin(value = "1", message = "Ціна має бути більшою за нуль")
        @Digits(integer = 10, fraction = 2, message = "Некоректна ціна")
        BigDecimal price,

        @Size(max = 5000, message = "Опис має бути не довше 5000 символів")
        String description,

        @Size(max = 20, message = "Можна додати не більше 20 фото")
        List<@NotBlank(message = "Посилання на фото не може бути порожнім")
             @Size(max = 1000, message = "Посилання на фото задовге")
             @Pattern(regexp = "^https?://\\S+$", message = "Посилання на фото має починатися з http:// або https://")
             String> photoUrls) {
}
