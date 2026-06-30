package tn.covoiturage.covoiturage_app.dto;

import tn.covoiturage.covoiturage_app.model.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverDocumentResponseDTO {
    private Long id;
    private Long conducteurId;
    private String conducteurNom;
    private String numeroCin;
    private String cinRectoUrl;
    private String cinVersoUrl;
    private String numeroPermis;
    private String permisUrl;
    private LocalDate dateExpirationPermis;
    private String numeroAssurance;
    private String assuranceUrl;
    private LocalDate dateExpirationAssurance;
    private String carteGriseUrl;
    private String photoVehiculeUrl;
    private String photoProfilUrl;
    private DocumentStatus statut;
    private String commentaireAdmin;
    private LocalDateTime dateSoumission;
    private LocalDateTime dateValidation;
}