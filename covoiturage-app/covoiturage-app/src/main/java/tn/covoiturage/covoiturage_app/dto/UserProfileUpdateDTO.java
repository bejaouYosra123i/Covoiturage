package tn.covoiturage.covoiturage_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileUpdateDTO {
    private String nom;
    private String prenom;
    private String telephone;
    private String preferences;
    private String methodePaiement;
}
