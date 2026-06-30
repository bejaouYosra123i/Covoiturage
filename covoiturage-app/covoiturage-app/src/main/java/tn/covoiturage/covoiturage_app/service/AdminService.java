package tn.covoiturage.covoiturage_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.covoiturage.covoiturage_app.dto.AdminStatsDTO;
import tn.covoiturage.covoiturage_app.model.Role;
import tn.covoiturage.covoiturage_app.repository.ReservationRepository;
import tn.covoiturage.covoiturage_app.repository.TripRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final ReservationRepository reservationRepository;

    public AdminStatsDTO getGlobalStats() {
        return AdminStatsDTO.builder()
                .totalUsers(userRepository.count())
                .totalPassagers(userRepository.countByRole(Role.PASSAGER))
                .totalConducteurs(userRepository.countByRole(Role.CONDUCTEUR))
                .totalTrips(tripRepository.count())
                .totalReservations(reservationRepository.count())
                .build();
    }
}
