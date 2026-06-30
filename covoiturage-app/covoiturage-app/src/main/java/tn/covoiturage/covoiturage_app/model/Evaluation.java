package tn.covoiturage.covoiturage_app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne
    @JoinColumn(name = "evaluateur_id", nullable = false)
    private User evaluateur;

    @ManyToOne
    @JoinColumn(name = "evalue_id", nullable = false)
    private User evalue;

    @Column(nullable = false)
    private Integer note;

    private String commentaire;

    @Column(nullable = false)
    private LocalDateTime dateEvaluation = LocalDateTime.now();
}