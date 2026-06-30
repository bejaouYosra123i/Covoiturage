package tn.covoiturage.covoiturage_app.dto;
import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
public class ReservationRequestDTO {

    @NotNull(message = "L'id du trajet est obligatoire")
    private Long tripId;

    @NotNull(message = "L'id du passager est obligatoire")
    private Long passagerId;

    @NotNull(message = "Le nombre de places est obligatoire")
    @Min(value = 1, message = "Au moins 1 place")
    private Integer nombrePlaces;
}