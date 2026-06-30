package tn.covoiturage.covoiturage_app.service;

import tn.covoiturage.covoiturage_app.dto.TripRequestDTO;
import tn.covoiturage.covoiturage_app.dto.TripResponseDTO;
import tn.covoiturage.covoiturage_app.model.*;
import tn.covoiturage.covoiturage_app.repository.DriverDocumentRepository;
import tn.covoiturage.covoiturage_app.repository.TripRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import tn.covoiturage.covoiturage_app.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverDocumentRepository driverDocumentRepository;

    public TripResponseDTO createTrip(TripRequestDTO dto) {
        User conducteur = userRepository.findById(dto.getConducteurId())
                .orElseThrow(() -> new IllegalArgumentException("Conducteur introuvable"));

        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new IllegalArgumentException("Véhicule introuvable"));

        // Sécurité : on vérifie que le véhicule appartient bien à ce conducteur
        if (!vehicle.getConducteur().getId().equals(conducteur.getId())) {
            throw new IllegalArgumentException("Ce véhicule n'appartient pas à ce conducteur");
        }

        if (dto.getPlacesTotal() > vehicle.getNombrePlaces()) {
            throw new IllegalArgumentException("Le nombre de places dépasse la capacité du véhicule");
        }

        Trip trip = new Trip();
        trip.setVilleDepart(dto.getVilleDepart());
        trip.setVilleArrivee(dto.getVilleArrivee());
        trip.setAdresseDepart(dto.getAdresseDepart());
        trip.setAdresseArrivee(dto.getAdresseArrivee());
        trip.setDateDepart(dto.getDateDepart());
        trip.setPlacesTotal(dto.getPlacesTotal());
        trip.setPlacesDisponibles(dto.getPlacesTotal()); // au départ, toutes les places sont libres
        trip.setPrixParPlace(dto.getPrixParPlace());
        trip.setConducteur(conducteur);
        trip.setVehicle(vehicle);
        trip.setStatut(TripStatus.PLANIFIE);

        Trip saved = tripRepository.save(trip);
        return toResponseDTO(saved);
    }

    public List<TripResponseDTO> getAllTrips() {
        return tripRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    public TripResponseDTO getTripById(Long id) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable"));
        return toResponseDTO(trip);
    }

    public List<TripResponseDTO> searchTrips(String villeDepart, String villeArrivee, LocalDate date) {
        LocalDateTime dateDebut = (date != null) ? date.atStartOfDay() : null;
        LocalDateTime dateFin   = (date != null) ? date.atTime(LocalTime.MAX) : null;

        return tripRepository.searchFlexible(villeDepart.trim(), villeArrivee.trim(), dateDebut, dateFin)
                .stream().map(this::toResponseDTO).toList();
    }

    public TripResponseDTO cancelTrip(Long id) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable"));
        trip.setStatut(TripStatus.ANNULE);
        return toResponseDTO(tripRepository.save(trip));
    }

    private TripResponseDTO toResponseDTO(Trip trip) {
        return new TripResponseDTO(
                trip.getId(),
                trip.getVilleDepart(),
                trip.getVilleArrivee(),
                trip.getAdresseDepart(),
                trip.getAdresseArrivee(),
                trip.getDateDepart(),
                trip.getPlacesTotal(),
                trip.getPlacesDisponibles(),
                trip.getPrixParPlace(),
                trip.getStatut(),
                trip.getConducteur().getId(),
                trip.getConducteur().getNom() + " " + trip.getConducteur().getPrenom(),
                trip.getVehicle().getId(),
                trip.getVehicle().getMarque() + " " + trip.getVehicle().getModele()
        );
    }
}