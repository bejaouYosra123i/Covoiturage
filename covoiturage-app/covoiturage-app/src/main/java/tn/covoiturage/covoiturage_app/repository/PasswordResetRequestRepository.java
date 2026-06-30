package tn.covoiturage.covoiturage_app.repository;


import tn.covoiturage.covoiturage_app.model.PasswordResetRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetRequestRepository extends JpaRepository<PasswordResetRequest, Long> {
    Optional<PasswordResetRequest> findByEmail(String email);
    void deleteByEmail(String email);
}