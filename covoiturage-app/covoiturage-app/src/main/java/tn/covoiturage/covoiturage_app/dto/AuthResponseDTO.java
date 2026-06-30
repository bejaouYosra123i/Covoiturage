package tn.covoiturage.covoiturage_app.dto;
import tn.covoiturage.covoiturage_app.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String token;
    private Long userId;
    private String nom;
    private String prenom;
    private String email;
    private Role role;
}