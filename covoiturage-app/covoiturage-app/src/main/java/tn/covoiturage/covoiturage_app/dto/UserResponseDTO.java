package tn.covoiturage.covoiturage_app.dto;
import tn.covoiturage.covoiturage_app.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private Role role;
    private LocalDateTime dateInscription;
    private String photoProfilUrl;
    private String preferences;
    private String methodePaiement;
    private boolean actif;
}