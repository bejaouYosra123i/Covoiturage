package tn.covoiturage.covoiturage_app.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import tn.covoiturage.covoiturage_app.dto.VehicleRequestDTO;
import tn.covoiturage.covoiturage_app.dto.VehicleResponseDTO;
import tn.covoiturage.covoiturage_app.service.VehicleService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @PostMapping
    public ResponseEntity<VehicleResponseDTO> createVehicle(@Valid @RequestBody VehicleRequestDTO dto) {
        VehicleResponseDTO created = vehicleService.createVehicle(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @GetMapping
    public ResponseEntity<List<VehicleResponseDTO>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/conducteur/{conducteurId}")
    public ResponseEntity<List<VehicleResponseDTO>> getByConducteur(@PathVariable Long conducteurId) {
        return ResponseEntity.ok(vehicleService.getVehiclesByConducteur(conducteurId));
    }
}