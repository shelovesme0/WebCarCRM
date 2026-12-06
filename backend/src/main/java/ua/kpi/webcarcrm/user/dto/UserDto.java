package ua.kpi.webcarcrm.user.dto;

import java.time.LocalDateTime;

import ua.kpi.webcarcrm.common.dto.PersonDto;

/** Public view of a user (no password hash). */
public record UserDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String role,
        LocalDateTime createdAt) {

    /** Short reference embedded in requests of other modules. */
    public PersonDto toPerson() {
        return new PersonDto(id, firstName, lastName, email);
    }
}
