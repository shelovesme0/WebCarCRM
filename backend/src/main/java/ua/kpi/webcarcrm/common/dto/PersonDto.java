package ua.kpi.webcarcrm.common.dto;

/**
 * Short reference to a user (client or manager) embedded in request DTOs of other modules.
 *
 * @param id        user id
 * @param firstName first name
 * @param lastName  last name
 * @param email     email
 */
public record PersonDto(Long id, String firstName, String lastName, String email) {
}
