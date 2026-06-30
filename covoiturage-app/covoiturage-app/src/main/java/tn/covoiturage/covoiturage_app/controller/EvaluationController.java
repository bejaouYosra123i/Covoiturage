package tn.covoiturage.covoiturage_app.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import tn.covoiturage.covoiturage_app.dto.EvaluationRequestDTO;
import tn.covoiturage.covoiturage_app.dto.EvaluationResponseDTO;
import tn.covoiturage.covoiturage_app.dto.UserRatingDTO;
import tn.covoiturage.covoiturage_app.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<EvaluationResponseDTO> createEvaluation(@Valid @RequestBody EvaluationRequestDTO dto) {
        EvaluationResponseDTO created = evaluationService.createEvaluation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<EvaluationResponseDTO>> getByEvalue(@PathVariable Long userId) {
        return ResponseEntity.ok(evaluationService.getByEvalue(userId));
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<EvaluationResponseDTO>> getByTrip(@PathVariable Long tripId) {
        return ResponseEntity.ok(evaluationService.getByTrip(tripId));
    }

    @GetMapping("/user/{userId}/rating")
    public ResponseEntity<UserRatingDTO> getRating(@PathVariable Long userId) {
        return ResponseEntity.ok(evaluationService.getRatingForUser(userId));
    }
}