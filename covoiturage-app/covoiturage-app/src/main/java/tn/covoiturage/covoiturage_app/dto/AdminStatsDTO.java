package tn.covoiturage.covoiturage_app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminStatsDTO {
    private long totalUsers;
    private long totalPassagers;
    private long totalConducteurs;
    private long totalTrips;
    private long totalReservations;
}
