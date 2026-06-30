package tn.covoiturage.covoiturage_app.controller;


import org.springframework.security.access.prepost.PreAuthorize;
import tn.covoiturage.covoiturage_app.dto.DocumentValidationDTO;
import tn.covoiturage.covoiturage_app.dto.DriverDocumentRequestDTO;
import tn.covoiturage.covoiturage_app.dto.DriverDocumentResponseDTO;
import tn.covoiturage.covoiturage_app.service.DriverDocumentService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/driver-documents")
@RequiredArgsConstructor
public class DriverDocumentController {

    private final DriverDocumentService driverDocumentService;

    @PreAuthorize("hasRole('CONDUCTEUR')")
    @PostMapping
    public ResponseEntity<DriverDocumentResponseDTO> submitDocuments(@Valid @RequestBody DriverDocumentRequestDTO dto) {
        DriverDocumentResponseDTO created = driverDocumentService.submitDocuments(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @GetMapping
    public ResponseEntity<java.util.List<DriverDocumentResponseDTO>> getAllDocuments() {
        return ResponseEntity.ok(driverDocumentService.getAllDocuments());
    }

    @PreAuthorize("isAuthenticated()")

    @GetMapping("/conducteur/{conducteurId}")
    public ResponseEntity<DriverDocumentResponseDTO> getByConducteur(@PathVariable Long conducteurId) {
        return ResponseEntity.ok(driverDocumentService.getByConducteur(conducteurId));
    }


    @PutMapping("/{id}/validate")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<DriverDocumentResponseDTO> validate(@PathVariable Long id) {
        return ResponseEntity.ok(driverDocumentService.validateDocuments(id));
    }

    @PutMapping("/{id}/refuse")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<DriverDocumentResponseDTO> refuse(
            @PathVariable Long id,
            @Valid @RequestBody DocumentValidationDTO dto
    ) {
        return ResponseEntity.ok(driverDocumentService.refuseDocuments(id, dto.getCommentaire()));
    }
}