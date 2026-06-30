package tn.covoiturage.covoiturage_app.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRatingDTO {
    private Long userId;
    private String nomComplet;
    private Double moyenne;
    private Long nombreEvaluations;
}