package tn.covoiturage.covoiturage_app.dto;

import tn.covoiturage.covoiturage_app.model.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {
    private Long id;
    private Long tripId;
    private String villeDepart;
    private String villeArrivee;
    private LocalDateTime dateDepart;
    private Long passagerId;
    private String passagerNom;
    private Integer nombrePlaces;
    private BigDecimal prixTotal;
    private ReservationStatus statut;
    private LocalDateTime dateReservation;
    private Long conducteurId;
    private String conducteurNom;
}