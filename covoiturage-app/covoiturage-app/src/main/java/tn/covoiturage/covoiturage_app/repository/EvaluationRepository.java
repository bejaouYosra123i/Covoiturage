package tn.covoiturage.covoiturage_app.repository;

import tn.covoiturage.covoiturage_app.model.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByEvalueId(Long evalueId);
    List<Evaluation> findByTripId(Long tripId);
    boolean existsByTripIdAndEvaluateurIdAndEvalueId(Long tripId, Long evaluateurId, Long evalueId);
}