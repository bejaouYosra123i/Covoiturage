package tn.covoiturage.covoiturage_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponseDTO {
    private Long id;
    private String marque;
    private String modele;
    private String immatriculation;
    private Integer nombrePlaces;
    private String couleur;
    private String photoUrl;
    private Long conducteurId;
    private String conducteurNom;
}