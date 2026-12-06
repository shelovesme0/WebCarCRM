package ua.kpi.webcarcrm.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Editable profile fields (FR-4). Email is the login and is not editable. */
public record UpdateProfileRequest(
        @NotBlank(message = "Вкажіть ім'я")
        @Size(max = 100, message = "Ім'я має бути не довше 100 символів")
        String firstName,

        @NotBlank(message = "Вкажіть прізвище")
        @Size(max = 100, message = "Прізвище має бути не довше 100 символів")
        String lastName,

        @Pattern(regexp = ValidationPatterns.PHONE, message = "Некоректний номер телефону")
        String phone) {
}
