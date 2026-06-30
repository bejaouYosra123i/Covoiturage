package tn.covoiturage.covoiturage_app.repository;
import tn.covoiturage.covoiturage_app.model.DriverDocument;
import tn.covoiturage.covoiturage_app.model.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverDocumentRepository extends JpaRepository<DriverDocument, Long> {
    Optional<DriverDocument> findByConducteurId(Long conducteurId);
    List<DriverDocument> findByStatut(DocumentStatus statut);
}