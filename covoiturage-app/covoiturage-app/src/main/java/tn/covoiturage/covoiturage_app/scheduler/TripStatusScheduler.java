package tn.covoiturage.covoiturage_app.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.covoiturage.covoiturage_app.repository.TripRepository;

import java.time.LocalDateTime;

/**
 * Tâche d'arrière-plan exécutée toutes les minutes.
 * Met à jour automatiquement le statut des trajets :
 *   PLANIFIE → EN_COURS  dès que l'heure de départ est atteinte
 *   EN_COURS → TERMINE   3 heures après l'heure de départ (durée moyenne d'un trajet)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TripStatusScheduler {

    private final TripRepository tripRepository;

    // Durée moyenne estimée d'un trajet (en heures).
    // Après ce délai suivant l'heure de départ, le trajet passe à TERMINE.
    private static final int TRIP_DURATION_HOURS = 3;

    @Scheduled(fixedRate = 60_000) // Exécuté toutes les 60 secondes
    @Transactional
    public void updateTripStatuses() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoffForTermine = now.minusHours(TRIP_DURATION_HOURS);

        // 1. PLANIFIE → EN_COURS : trajets dont l'heure de départ est passée
        int enCours = tripRepository.markAsEnCours(now);
        if (enCours > 0) {
            log.info("[TripScheduler] {} trajet(s) passé(s) à EN_COURS", enCours);
        }

        // 2. EN_COURS → TERMINE : trajets dont l'heure de départ + 3h est passée
        int termines = tripRepository.markAsTermine(cutoffForTermine);
        if (termines > 0) {
            log.info("[TripScheduler] {} trajet(s) passé(s) à TERMINE", termines);
        }
    }
}
