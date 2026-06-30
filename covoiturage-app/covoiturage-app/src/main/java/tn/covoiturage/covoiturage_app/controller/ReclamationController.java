package tn.covoiturage.covoiturage_app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.covoiturage.covoiturage_app.dto.ReclamationRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ReclamationResponseDTO;
import tn.covoiturage.covoiturage_app.service.ReclamationService;

import java.util.List;

@RestController
@RequestMapping("/api/reclamations")
@RequiredArgsConstructor
public class ReclamationController {

    private final ReclamationService reclamationService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReclamationResponseDTO> submitReclamation(@Valid @RequestBody ReclamationRequestDTO dto) {
        ReclamationResponseDTO created = reclamationService.submitReclamation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<List<ReclamationResponseDTO>> getAllReclamations() {
        return ResponseEntity.ok(reclamationService.getAllReclamations());
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<ReclamationResponseDTO> resolveReclamation(@PathVariable Long id) {
        return ResponseEntity.ok(reclamationService.resolveReclamation(id));
    }
}
