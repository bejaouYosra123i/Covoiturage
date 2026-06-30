package tn.covoiturage.covoiturage_app.model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "driver_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "conducteur_id", nullable = false, unique = true)
    private User conducteur;

    @Column(nullable = false)
    private String numeroCin;

    private String cinRectoUrl;
    private String cinVersoUrl;

    @Column(nullable = false)
    private String numeroPermis;

    private String permisUrl;

    private LocalDate dateExpirationPermis;

    private String numeroAssurance;

    private String assuranceUrl;

    private LocalDate dateExpirationAssurance;

    private String carteGriseUrl;

    private String photoVehiculeUrl;

    private String photoProfilUrl;

    @Column(nullable = false)
    private boolean complet = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus statut = DocumentStatus.EN_ATTENTE;

    private String commentaireAdmin;

    @Column(nullable = false)
    private LocalDateTime dateSoumission = LocalDateTime.now();

    private LocalDateTime dateValidation;
}