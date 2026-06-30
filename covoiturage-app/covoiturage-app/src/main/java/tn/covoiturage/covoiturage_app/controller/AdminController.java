package tn.covoiturage.covoiturage_app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.covoiturage.covoiturage_app.dto.AdminStatsDTO;
import tn.covoiturage.covoiturage_app.service.AdminService;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDTO> getGlobalStats() {
        return ResponseEntity.ok(adminService.getGlobalStats());
    }
}
