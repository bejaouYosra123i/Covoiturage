package tn.covoiturage.covoiturage_app.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import tn.covoiturage.covoiturage_app.dto.ReservationRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ReservationResponseDTO;
import tn.covoiturage.covoiturage_app.service.ReservationService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    @PreAuthorize("hasRole('PASSAGER')")
    @PostMapping
    public ResponseEntity<ReservationResponseDTO> createReservation(@Valid @RequestBody ReservationRequestDTO dto) {
        ReservationResponseDTO created = reservationService.createReservation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/passager/{passagerId}")
    public ResponseEntity<List<ReservationResponseDTO>> getByPassager(@PathVariable Long passagerId) {
        return ResponseEntity.ok(reservationService.getByPassager(passagerId));
    }
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<ReservationResponseDTO>> getByTrip(@PathVariable Long tripId) {
        return ResponseEntity.ok(reservationService.getByTrip(tripId));
    }
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponseDTO> cancelReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.cancelReservation(id));
    }
}