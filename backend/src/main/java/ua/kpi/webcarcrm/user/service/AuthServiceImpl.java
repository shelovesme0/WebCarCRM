package ua.kpi.webcarcrm.user.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kpi.webcarcrm.common.exception.BadRequestException;
import ua.kpi.webcarcrm.common.exception.ConflictException;
import ua.kpi.webcarcrm.security.model.AuthenticatedUser;
import ua.kpi.webcarcrm.security.service.JwtService;
import ua.kpi.webcarcrm.user.dto.AuthResponse;
import ua.kpi.webcarcrm.user.dto.LoginRequest;
import ua.kpi.webcarcrm.user.dto.RegisterRequest;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.model.Role;
import ua.kpi.webcarcrm.user.model.User;
import ua.kpi.webcarcrm.user.repository.UserRepository;

/** Default {@link AuthService}: BCrypt password hashes and JWT tokens. */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String INVALID_CREDENTIALS = "Невірний email або пароль";
    /** BCrypt uses at most 72 bytes of a password; Cyrillic letters take 2 bytes in UTF-8. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public UserDto register(RegisterRequest request) {
        if (!request.password().equals(request.passwordConfirmation())) {
            throw new BadRequestException("Перевірте правильність заповнення полів",
                    Map.of("passwordConfirmation", "Паролі не збігаються"));
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            // Without this check BCrypt throws and the client gets 500 instead of a validation error.
            throw new BadRequestException("Перевірте правильність заповнення полів",
                    Map.of("password", "Пароль задовгий: не більше 72 байтів (близько 36 літер кирилицею)"));
        }
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Користувач з таким email вже зареєстрований");
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CLIENT);
        return UserMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new BadCredentialsException(INVALID_CREDENTIALS));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        String token = jwtService.generateToken(
                new AuthenticatedUser(user.getId(), user.getEmail(), user.getRole().name()));
        return new AuthResponse(token, jwtService.getLifetimeSeconds(), UserMapper.toDto(user));
    }

    /** Emails are stored lower-case so that uniqueness and login are case-insensitive. */
    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
