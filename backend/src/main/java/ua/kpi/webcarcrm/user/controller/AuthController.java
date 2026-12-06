package ua.kpi.webcarcrm.user.controller;

import java.time.Duration;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import ua.kpi.webcarcrm.common.exception.TooManyRequestsException;
import ua.kpi.webcarcrm.security.ratelimit.RateLimitProperties;
import ua.kpi.webcarcrm.security.ratelimit.RateLimiter;
import ua.kpi.webcarcrm.user.dto.AuthResponse;
import ua.kpi.webcarcrm.user.dto.LoginRequest;
import ua.kpi.webcarcrm.user.dto.RegisterRequest;
import ua.kpi.webcarcrm.user.dto.UserDto;
import ua.kpi.webcarcrm.user.service.AuthService;

/**
 * Public endpoints for registration and login.
 *
 * <p>Both are rate-limited: per IP address against mass registration and password guessing,
 * and per email so one account cannot be brute-forced from many addresses.</p>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String TOO_MANY = "Забагато спроб. Спробуйте пізніше";

    private final AuthService authService;
    private final RateLimiter rateLimiter;
    private final RateLimitProperties limits;

    public AuthController(AuthService authService, RateLimiter rateLimiter, RateLimitProperties limits) {
        this.authService = authService;
        this.rateLimiter = rateLimiter;
        this.limits = limits;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        limit("register-ip:" + http.getRemoteAddr(), limits.registerPerIpPerHour(), Duration.ofHours(1));
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        limit("login-ip:" + http.getRemoteAddr(), limits.loginPerIpPerMinute(), Duration.ofMinutes(1));
        limit("login-email:" + request.email().trim().toLowerCase(Locale.ROOT),
                limits.loginPerEmailPer15Min(), Duration.ofMinutes(15));
        return authService.login(request);
    }

    private void limit(String key, int max, Duration window) {
        if (!rateLimiter.tryAcquire(key, max, window)) {
            throw new TooManyRequestsException(TOO_MANY);
        }
    }
}
