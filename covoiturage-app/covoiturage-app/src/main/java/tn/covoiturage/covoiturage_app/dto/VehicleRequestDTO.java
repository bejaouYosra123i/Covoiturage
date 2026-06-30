package tn.covoiturage.covoiturage_app.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class VehicleRequestDTO {

    @NotBlank(message = "La marque est obligatoire")
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;

    @NotBlank(message = "L'immatriculation est obligatoire")
    private String immatriculation;

    @NotNull(message = "Le nombre de places est obligatoire")
    private Integer nombrePlaces;

    private String couleur;

    private String photoUrl;

    @NotNull(message = "L'id du conducteur est obligatoire")
    private Long conducteurId;
}