package ua.kpi.webcarcrm.user.dto;

import jakarta.validation.constraints.NotBlank;

/** Login form (FR-3). */
public record LoginRequest(
        @NotBlank(message = "Вкажіть email")
        String email,

        @NotBlank(message = "Вкажіть пароль")
        String password) {
}
