package ua.kpi.webcarcrm.user.service;

import ua.kpi.webcarcrm.user.dto.AuthResponse;
import ua.kpi.webcarcrm.user.dto.LoginRequest;
import ua.kpi.webcarcrm.user.dto.RegisterRequest;
import ua.kpi.webcarcrm.user.dto.UserDto;

/** Registration and login of users. */
public interface AuthService {

    /**
     * Registers a new client (FR-2).
     *
     * @param request registration form
     * @return the created user
     * @throws ua.kpi.webcarcrm.common.exception.BadRequestException if the password confirmation does not match
     * @throws ua.kpi.webcarcrm.common.exception.ConflictException   if the email is already registered
     */
    UserDto register(RegisterRequest request);

    /**
     * Checks credentials and issues a JWT (FR-3).
     *
     * @param request email and password
     * @return token and user info
     * @throws org.springframework.security.authentication.BadCredentialsException if the email or password is wrong
     */
    AuthResponse login(LoginRequest request);
}
