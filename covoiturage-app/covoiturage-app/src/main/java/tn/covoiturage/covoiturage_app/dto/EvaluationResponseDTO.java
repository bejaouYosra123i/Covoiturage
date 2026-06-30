package tn.covoiturage.covoiturage_app.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationResponseDTO {
    private Long id;
    private Long tripId;
    private Long evaluateurId;
    private String evaluateurNom;
    private Long evalueId;
    private String evalueNom;
    private Integer note;
    private String commentaire;
    private LocalDateTime dateEvaluation;
}