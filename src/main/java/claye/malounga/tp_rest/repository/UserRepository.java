package claye.malounga.tp_rest.repository;

import claye.malounga.tp_rest.entity.User;
import claye.malounga.tp_rest.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);
}
