package ua.kpi.webcarcrm.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registration form (FR-2). Password confirmation is checked in the service. */
public record RegisterRequest(
        @NotBlank(message = "Вкажіть ім'я")
        @Size(max = 100, message = "Ім'я має бути не довше 100 символів")
        String firstName,

        @NotBlank(message = "Вкажіть прізвище")
        @Size(max = 100, message = "Прізвище має бути не довше 100 символів")
        String lastName,

        @NotBlank(message = "Вкажіть email")
        @Email(message = "Некоректний email")
        @Size(max = 255, message = "Email має бути не довше 255 символів")
        String email,

        @NotBlank(message = "Вкажіть пароль")
        @Size(min = 8, max = 72, message = "Пароль має містити від 8 до 72 символів")
        @Pattern(regexp = ValidationPatterns.PASSWORD, message = "Пароль має містити щонайменше одну літеру та одну цифру")
        String password,

        @NotBlank(message = "Підтвердіть пароль")
        String passwordConfirmation) {
}
