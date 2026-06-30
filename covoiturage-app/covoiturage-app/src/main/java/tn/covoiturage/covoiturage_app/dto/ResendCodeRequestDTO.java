package tn.covoiturage.covoiturage_app.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

@Data
public class ResendCodeRequestDTO {

    @Email(message = "Email invalide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;
}