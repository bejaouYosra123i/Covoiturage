package tn.covoiturage.covoiturage_app.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import tn.covoiturage.covoiturage_app.dto.TripRequestDTO;
import tn.covoiturage.covoiturage_app.dto.TripResponseDTO;
import tn.covoiturage.covoiturage_app.service.TripService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public ResponseEntity<TripResponseDTO> createTrip(@Valid @RequestBody TripRequestDTO dto) {
        TripResponseDTO created = tripService.createTrip(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TripResponseDTO>> getAllTrips() {
        return ResponseEntity.ok(tripService.getAllTrips());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponseDTO> getTripById(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.getTripById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TripResponseDTO>> search(
            @RequestParam String villeDepart,
            @RequestParam String villeArrivee,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(tripService.searchTrips(villeDepart, villeArrivee, date));
    }
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<TripResponseDTO> cancelTrip(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.cancelTrip(id));
    }
}