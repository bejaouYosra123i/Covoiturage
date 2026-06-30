package tn.covoiturage.covoiturage_app.dto;


import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data
public class ForgotPasswordRequestDTO {

    @Email(message = "Email invalide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;
}