package tn.covoiturage.covoiturage_app.repository;

import tn.covoiturage.covoiturage_app.model.Reservation;
import tn.covoiturage.covoiturage_app.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByPassagerId(Long passagerId);
    List<Reservation> findByTripId(Long tripId);
    boolean existsByTripIdAndPassagerIdAndStatut(Long tripId, Long passagerId, ReservationStatus statut);
}