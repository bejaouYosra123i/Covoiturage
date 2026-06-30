package tn.covoiturage.covoiturage_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.covoiturage.covoiturage_app.model.Reclamation;
import java.util.List;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {
    List<Reclamation> findByPlaignantId(Long plaignantId);
    List<Reclamation> findByConcerneId(Long concerneId);
}
