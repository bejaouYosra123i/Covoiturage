package tn.covoiturage.covoiturage_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.covoiturage.covoiturage_app.model.ReclamationStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReclamationResponseDTO {
    private Long id;
    private Long plaignantId;
    private String plaignantNom;
    private Long concerneId;
    private String concerneNom;
    private Long trajetId;
    private String motif;
    private String description;
    private ReclamationStatus statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateTraitement;
}
