package ua.kpi.webcarcrm.user.dto;

/**
 * Successful login result.
 *
 * @param token     JWT to send as {@code Authorization: Bearer <token>}
 * @param expiresIn token lifetime in seconds
 * @param user      the logged-in user
 */
public record AuthResponse(String token, long expiresIn, UserDto user) {
}
