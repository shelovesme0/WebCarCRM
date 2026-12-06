package ua.kpi.webcarcrm.security.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import ua.kpi.webcarcrm.security.filter.JwtAuthenticationFilter;
import ua.kpi.webcarcrm.security.handler.RestAccessDeniedHandler;
import ua.kpi.webcarcrm.security.handler.RestAuthenticationEntryPoint;

/**
 * HTTP security: stateless JWT authentication, CORS limited to the frontend origin,
 * and URL-level access rules.
 *
 * <p>Role checks for individual endpoints (e.g. MANAGER only) are declared on
 * controller methods with {@code @PreAuthorize}, enabled by {@link EnableMethodSecurity}.</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtFilter,
                                                   RestAuthenticationEntryPoint authenticationEntryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> { })
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/health", "/api/auth/**").permitAll()
                        // Guests may browse the catalogue and car details.
                        .requestMatchers(HttpMethod.GET, "/api/cars", "/api/cars/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Roles are checked here, before request bodies are validated, so a wrong role
                        // always gets 403. @PreAuthorize on the controllers stays as a second barrier.
                        .requestMatchers("/api/cars", "/api/cars/**", "/api/statistics").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/purchases", "/api/test-drives", "/api/service-requests")
                                .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/purchases/*/status", "/api/test-drives/*/status",
                                "/api/service-requests/*").hasRole("MANAGER")
                        .requestMatchers("/api/purchases/**", "/api/test-drives/**", "/api/service-requests/**")
                                .hasRole("CLIENT")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** BCrypt hashing for user passwords; plain-text passwords are never stored. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) {
        CorsConfiguration config = new CorsConfiguration();
        // CORS_ORIGIN may list several origins separated by commas (e.g. the hosting URL and the domain).
        config.setAllowedOrigins(Arrays.stream(corsProperties.origin().split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
