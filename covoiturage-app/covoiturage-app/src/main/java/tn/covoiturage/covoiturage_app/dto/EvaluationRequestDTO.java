package tn.covoiturage.covoiturage_app.dto;
import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
public class EvaluationRequestDTO {

    @NotNull(message = "L'id du trajet est obligatoire")
    private Long tripId;

    @NotNull(message = "L'id de l'évaluateur est obligatoire")
    private Long evaluateurId;

    @NotNull(message = "L'id de la personne évaluée est obligatoire")
    private Long evalueId;

    @NotNull(message = "La note est obligatoire")
    @Min(value = 1, message = "La note minimale est 1")
    @Max(value = 5, message = "La note maximale est 5")
    private Integer note;

    private String commentaire;
}