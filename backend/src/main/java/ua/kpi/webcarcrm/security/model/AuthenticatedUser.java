package ua.kpi.webcarcrm.security.model;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * Identity of the caller, restored from the JWT on every request.
 * Controllers receive it via {@code @AuthenticationPrincipal}.
 *
 * @param id    user id
 * @param email user email
 * @param role  role name: {@code CLIENT} or {@code MANAGER}
 */
public record AuthenticatedUser(Long id, String email, String role) {

    /** Whether the caller is a dealership manager. */
    public boolean isManager() {
        return "MANAGER".equals(role);
    }

    /** Spring Security authorities, e.g. {@code ROLE_MANAGER}, used by {@code hasRole(...)} checks. */
    public List<GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
