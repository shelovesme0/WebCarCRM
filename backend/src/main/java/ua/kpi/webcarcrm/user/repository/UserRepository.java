package ua.kpi.webcarcrm.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ua.kpi.webcarcrm.user.model.Role;
import ua.kpi.webcarcrm.user.model.User;

/** Data access for {@link User}. Internal to the user module. */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);
}
