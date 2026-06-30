package tn.covoiturage.covoiturage_app.repository;

import tn.covoiturage.covoiturage_app.model.Trip;
import tn.covoiturage.covoiturage_app.model.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByConducteurId(Long conducteurId);

    List<Trip> findByStatut(TripStatus statut);

    // Ancienne méthode (gardée pour compatibilité interne)
    List<Trip> findByVilleDepartIgnoreCaseAndVilleArriveeIgnoreCaseAndDateDepartBetween(
            String villeDepart, String villeArrivee, LocalDateTime debut, LocalDateTime fin
    );

    /**
     * Recherche flexible :
     * - Correspondance partielle insensible à la casse (LIKE) sur les villes
     * - Date optionnelle : si dateDebut/dateFin sont null, on ignore le filtre date
     * - Exclut les trajets annulés
     */
    @Query("SELECT t FROM Trip t WHERE " +
           "LOWER(t.villeDepart) LIKE LOWER(CONCAT('%', :villeDepart, '%')) AND " +
           "LOWER(t.villeArrivee) LIKE LOWER(CONCAT('%', :villeArrivee, '%')) AND " +
           "t.statut = 'PLANIFIE' AND " +
           "(:dateDebut IS NULL OR t.dateDepart >= :dateDebut) AND " +
           "(:dateFin IS NULL OR t.dateDepart <= :dateFin) " +
           "ORDER BY t.dateDepart ASC")
    List<Trip> searchFlexible(
            @Param("villeDepart") String villeDepart,
            @Param("villeArrivee") String villeArrivee,
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin
    );

    /**
     * Met à jour en EN_COURS tous les trajets PLANIFIE dont la dateDepart est dépassée
     */
    @Modifying
    @Query("UPDATE Trip t SET t.statut = 'EN_COURS' " +
           "WHERE t.statut = 'PLANIFIE' AND t.dateDepart <= :now")
    int markAsEnCours(@Param("now") LocalDateTime now);

    /**
     * Met à jour en TERMINE tous les trajets EN_COURS depuis plus de X heures
     * (la durée estimée du voyage est passée en paramètre)
     */
    @Modifying
    @Query("UPDATE Trip t SET t.statut = 'TERMINE' " +
           "WHERE t.statut = 'EN_COURS' AND t.dateDepart <= :cutoff")
    int markAsTermine(@Param("cutoff") LocalDateTime cutoff);
}