package ua.kpi.webcarcrm.user.service;

import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.model.User;

/** Converts {@link User} entities to DTOs so entities never leave the module. */
final class UserMapper {

    private UserMapper() {
    }

    static UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getCreatedAt());
    }
}
