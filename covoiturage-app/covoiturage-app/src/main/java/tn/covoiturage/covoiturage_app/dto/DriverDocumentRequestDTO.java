package tn.covoiturage.covoiturage_app.dto;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Data
public class DriverDocumentRequestDTO {

    @NotNull(message = "L'id du conducteur est obligatoire")
    private Long conducteurId;

    @NotBlank(message = "Le numéro CIN est obligatoire")
    private String numeroCin;

    private String cinRectoUrl;
    private String cinVersoUrl;

    @NotBlank(message = "Le numéro de permis est obligatoire")
    private String numeroPermis;

    private String permisUrl;

    private LocalDate dateExpirationPermis;

    private String numeroAssurance;
    private String assuranceUrl;
    private LocalDate dateExpirationAssurance;

    private String carteGriseUrl;
    private String photoVehiculeUrl;
    private String photoProfilUrl;
}