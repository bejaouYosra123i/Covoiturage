package tn.covoiturage.covoiturage_app.repository;
import tn.covoiturage.covoiturage_app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(tn.covoiturage.covoiturage_app.model.Role role);
}