package tn.covoiturage.covoiturage_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReclamationRequestDTO {
    @NotNull(message = "L'ID du plaignant est obligatoire")
    private Long plaignantId;

    @NotNull(message = "L'ID de l'utilisateur concerné est obligatoire")
    private Long concerneId;

    private Long trajetId; // Optionnel

    @NotBlank(message = "Le motif est obligatoire")
    private String motif;

    @NotBlank(message = "La description est obligatoire")
    private String description;
}
