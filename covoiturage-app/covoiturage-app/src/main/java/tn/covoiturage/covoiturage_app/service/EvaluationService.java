package tn.covoiturage.covoiturage_app.service;
import tn.covoiturage.covoiturage_app.dto.EvaluationRequestDTO;
import tn.covoiturage.covoiturage_app.dto.EvaluationResponseDTO;
import tn.covoiturage.covoiturage_app.dto.UserRatingDTO;
import tn.covoiturage.covoiturage_app.model.Evaluation;
import tn.covoiturage.covoiturage_app.model.Trip;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.EvaluationRepository;
import tn.covoiturage.covoiturage_app.repository.TripRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public EvaluationResponseDTO createEvaluation(EvaluationRequestDTO dto) {
        Trip trip = tripRepository.findById(dto.getTripId())
                .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable"));

        User evaluateur = userRepository.findById(dto.getEvaluateurId())
                .orElseThrow(() -> new IllegalArgumentException("Évaluateur introuvable"));

        User evalue = userRepository.findById(dto.getEvalueId())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur évalué introuvable"));

        if (evaluateur.getId().equals(evalue.getId())) {
            throw new IllegalArgumentException("Impossible de s'auto-évaluer");
        }

        boolean lieAuTrip = trip.getConducteur().getId().equals(evaluateur.getId())
                || trip.getConducteur().getId().equals(evalue.getId());
        if (!lieAuTrip) {
            throw new IllegalArgumentException("Cette évaluation ne correspond pas aux participants du trajet");
        }

        if (evaluationRepository.existsByTripIdAndEvaluateurIdAndEvalueId(
                trip.getId(), evaluateur.getId(), evalue.getId())) {
            throw new IllegalArgumentException("Vous avez déjà évalué cette personne pour ce trajet");
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setTrip(trip);
        evaluation.setEvaluateur(evaluateur);
        evaluation.setEvalue(evalue);
        evaluation.setNote(dto.getNote());
        evaluation.setCommentaire(dto.getCommentaire());

        Evaluation saved = evaluationRepository.save(evaluation);
        return toResponseDTO(saved);
    }

    public List<EvaluationResponseDTO> getByEvalue(Long evalueId) {
        return evaluationRepository.findByEvalueId(evalueId)
                .stream().map(this::toResponseDTO).toList();
    }

    public List<EvaluationResponseDTO> getByTrip(Long tripId) {
        return evaluationRepository.findByTripId(tripId)
                .stream().map(this::toResponseDTO).toList();
    }

    public UserRatingDTO getRatingForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        List<Evaluation> evaluations = evaluationRepository.findByEvalueId(userId);

        double moyenne = evaluations.isEmpty() ? 0.0 :
                evaluations.stream().mapToInt(Evaluation::getNote).average().orElse(0.0);

        return new UserRatingDTO(
                user.getId(),
                user.getNom() + " " + user.getPrenom(),
                Math.round(moyenne * 10) / 10.0, // arrondi à 1 décimale
                (long) evaluations.size()
        );
    }

    private EvaluationResponseDTO toResponseDTO(Evaluation evaluation) {
        return new EvaluationResponseDTO(
                evaluation.getId(),
                evaluation.getTrip().getId(),
                evaluation.getEvaluateur().getId(),
                evaluation.getEvaluateur().getNom() + " " + evaluation.getEvaluateur().getPrenom(),
                evaluation.getEvalue().getId(),
                evaluation.getEvalue().getNom() + " " + evaluation.getEvalue().getPrenom(),
                evaluation.getNote(),
                evaluation.getCommentaire(),
                evaluation.getDateEvaluation()
        );
    }
}