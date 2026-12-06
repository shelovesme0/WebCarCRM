package ua.kpi.webcarcrm.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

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
import ua.kpi.webcarcrm.user.service.AuthServiceImpl;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtService jwtService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtService);
    }

    private static RegisterRequest registration(String email, String password, String confirmation) {
        return new RegisterRequest("  Іван ", "Петренко", email, password, confirmation);
    }

    @Test
    void registerStoresBcryptHashLowercaseEmailAndClientRole() {
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        UserDto result = authService.register(registration(" Ivan@Example.com ", "Secret123", "Secret123"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        User user = saved.getValue();
        assertThat(user.getEmail()).isEqualTo("ivan@example.com");
        assertThat(user.getFirstName()).isEqualTo("Іван");
        assertThat(user.getRole()).isEqualTo(Role.CLIENT);
        assertThat(user.getPasswordHash()).isNotEqualTo("Secret123");
        assertThat(passwordEncoder.matches("Secret123", user.getPasswordHash())).isTrue();
        assertThat(result.role()).isEqualTo("CLIENT");
    }

    @Test
    void registerRejectsPasswordLongerThan72BytesInsteadOfFailing() {
        // 37 characters pass the length check, but Cyrillic letters take 2 bytes: 73 bytes for BCrypt.
        String password = "Пароль".repeat(6) + "1";
        assertThatThrownBy(() -> authService.register(registration("a@b.com", password, password)))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getFieldErrors()).containsKey("password"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsMismatchedPasswordConfirmation() {
        assertThatThrownBy(() -> authService.register(registration("a@b.com", "Secret123", "Other123")))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getFieldErrors())
                        .containsKey("passwordConfirmation"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registration("A@B.com", "Secret123", "Secret123")))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        User user = new User();
        user.setFirstName("Олена");
        user.setLastName("Менеджер");
        user.setEmail("m@b.com");
        user.setRole(Role.MANAGER);
        user.setPasswordHash(passwordEncoder.encode("Secret123"));
        when(userRepository.findByEmail("m@b.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(AuthenticatedUser.class))).thenReturn("jwt-token");
        when(jwtService.getLifetimeSeconds()).thenReturn(7200L);

        AuthResponse response = authService.login(new LoginRequest(" M@B.com ", "Secret123"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.user().role()).isEqualTo("MANAGER");
    }

    @Test
    void loginFailsWithSameErrorForWrongPasswordAndUnknownEmail() {
        User user = new User();
        user.setEmail("a@b.com");
        user.setRole(Role.CLIENT);
        user.setPasswordHash(passwordEncoder.encode("Secret123"));
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("nobody@b.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@b.com", "Wrong1234")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Невірний email або пароль");
        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@b.com", "Secret123")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Невірний email або пароль");
        verify(jwtService, never()).generateToken(any());
    }
}
