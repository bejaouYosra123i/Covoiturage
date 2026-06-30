package tn.covoiturage.covoiturage_app.dto;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class DocumentValidationDTO {

    @NotBlank(message = "Un commentaire est requis pour refuser un dossier")
    private String commentaire;
}