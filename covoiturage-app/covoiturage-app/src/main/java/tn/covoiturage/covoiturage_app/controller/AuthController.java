package tn.covoiturage.covoiturage_app.controller;

import tn.covoiturage.covoiturage_app.dto.AuthResponseDTO;
import tn.covoiturage.covoiturage_app.dto.LoginRequestDTO;
import tn.covoiturage.covoiturage_app.dto.RegisterRequestDTO;
import tn.covoiturage.covoiturage_app.dto.RegisterResponseDTO;
import tn.covoiturage.covoiturage_app.dto.VerifyCodeRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ResendCodeRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ForgotPasswordRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ForgotPasswordResponseDTO;
import tn.covoiturage.covoiturage_app.dto.ResetPasswordRequestDTO;
import tn.covoiturage.covoiturage_app.service.AuthService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> register(@Valid @RequestBody RegisterRequestDTO dto) {
        RegisterResponseDTO response = authService.register(dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/verify-registration")
    public ResponseEntity<AuthResponseDTO> verifyRegistration(@Valid @RequestBody VerifyCodeRequestDTO dto) {
        AuthResponseDTO response = authService.verifyRegistration(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-code")
    public ResponseEntity<RegisterResponseDTO> resendCode(@Valid @RequestBody ResendCodeRequestDTO dto) {
        RegisterResponseDTO response = authService.resendCode(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        AuthResponseDTO response = authService.login(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponseDTO> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO dto) {
        ForgotPasswordResponseDTO response = authService.forgotPassword(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ForgotPasswordResponseDTO> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO dto) {
        ForgotPasswordResponseDTO response = authService.resetPassword(dto);
        return ResponseEntity.ok(response);
    }
}