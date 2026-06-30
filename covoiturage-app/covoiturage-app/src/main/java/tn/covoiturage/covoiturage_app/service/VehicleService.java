package tn.covoiturage.covoiturage_app.service;

import tn.covoiturage.covoiturage_app.dto.VehicleRequestDTO;
import tn.covoiturage.covoiturage_app.dto.VehicleResponseDTO;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.model.Vehicle;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import tn.covoiturage.covoiturage_app.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleResponseDTO createVehicle(VehicleRequestDTO dto) {
        User conducteur = userRepository.findById(dto.getConducteurId())
                .orElseThrow(() -> new IllegalArgumentException("Conducteur introuvable"));

        Vehicle vehicle = new Vehicle();
        vehicle.setMarque(dto.getMarque());
        vehicle.setModele(dto.getModele());
        vehicle.setImmatriculation(dto.getImmatriculation());
        vehicle.setNombrePlaces(dto.getNombrePlaces());
        vehicle.setCouleur(dto.getCouleur());
        vehicle.setPhotoUrl(dto.getPhotoUrl());
        vehicle.setConducteur(conducteur);

        Vehicle saved = vehicleRepository.save(vehicle);
        return toResponseDTO(saved);
    }

    public List<VehicleResponseDTO> getAllVehicles() {
        return vehicleRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public List<VehicleResponseDTO> getVehiclesByConducteur(Long conducteurId) {
        return vehicleRepository.findByConducteurId(conducteurId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private VehicleResponseDTO toResponseDTO(Vehicle vehicle) {
        return new VehicleResponseDTO(
                vehicle.getId(),
                vehicle.getMarque(),
                vehicle.getModele(),
                vehicle.getImmatriculation(),
                vehicle.getNombrePlaces(),
                vehicle.getCouleur(),
                vehicle.getPhotoUrl(),
                vehicle.getConducteur().getId(),
                vehicle.getConducteur().getNom() + " " + vehicle.getConducteur().getPrenom()
        );
    }
}