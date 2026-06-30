package tn.covoiturage.covoiturage_app.dto;


import tn.covoiturage.covoiturage_app.model.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TripResponseDTO {
    private Long id;
    private String villeDepart;
    private String villeArrivee;
    private String adresseDepart;
    private String adresseArrivee;
    private LocalDateTime dateDepart;
    private Integer placesTotal;
    private Integer placesDisponibles;
    private BigDecimal prixParPlace;
    private TripStatus statut;
    private Long conducteurId;
    private String conducteurNom;
    private Long vehicleId;
    private String vehicleInfo;
}