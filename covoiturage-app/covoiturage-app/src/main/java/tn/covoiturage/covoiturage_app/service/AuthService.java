package tn.covoiturage.covoiturage_app.service;

import org.springframework.beans.factory.annotation.Value;
import tn.covoiturage.covoiturage_app.dto.AuthResponseDTO;
import tn.covoiturage.covoiturage_app.dto.LoginRequestDTO;
import tn.covoiturage.covoiturage_app.dto.RegisterRequestDTO;
import tn.covoiturage.covoiturage_app.dto.RegisterResponseDTO;
import tn.covoiturage.covoiturage_app.dto.VerifyCodeRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ResendCodeRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ForgotPasswordRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ForgotPasswordResponseDTO;
import tn.covoiturage.covoiturage_app.dto.ResetPasswordRequestDTO;
import tn.covoiturage.covoiturage_app.email.EmailService;
import tn.covoiturage.covoiturage_app.model.PasswordResetRequest;
import tn.covoiturage.covoiturage_app.model.PendingRegistration;
import tn.covoiturage.covoiturage_app.model.Role;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.PasswordResetRequestRepository;
import tn.covoiturage.covoiturage_app.repository.PendingRegistrationRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import tn.covoiturage.covoiturage_app.security.CustomUserDetails;
import tn.covoiturage.covoiturage_app.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordResetRequestRepository passwordResetRequestRepository;
    private final PendingRegistrationRepository pendingRegistrationRepository;
    private final EmailService emailService;

    @Value("${app.verification.code-expiration-minutes}")
    private long codeExpirationMinutes;


    public RegisterResponseDTO register(RegisterRequestDTO dto) {
        String email = normalizeEmail(dto.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        String code = generateCode();

        PendingRegistration pending = pendingRegistrationRepository.findByEmail(email)
                .orElse(new PendingRegistration());

        pending.setEmail(email);
        pending.setNom(dto.getNom());
        pending.setPrenom(dto.getPrenom());
        pending.setMotDePasseHash(passwordEncoder.encode(dto.getMotDePasse()));
        pending.setTelephone(dto.getTelephone());
        pending.setRole(dto.getRole() != null ? dto.getRole() : Role.PASSAGER);
        pending.setCodeVerification(code);
        pending.setDateExpiration(LocalDateTime.now().plusMinutes(codeExpirationMinutes));

        pendingRegistrationRepository.save(pending);

        emailService.sendVerificationCode(email, dto.getPrenom(), code);

        return new RegisterResponseDTO(
                "Un code de vérification a été envoyé à votre adresse email",
                email
        );
    }

    public AuthResponseDTO verifyRegistration(VerifyCodeRequestDTO dto) {
        String email = normalizeEmail(dto.getEmail());
        String code = dto.getCode().trim();

        PendingRegistration pending = pendingRegistrationRepository.findByEmail(email)
                .orElseThrow(() -> {
                    if (userRepository.existsByEmail(email)) {
                        return new IllegalArgumentException("Ce compte est déjà activé. Veuillez vous connecter.");
                    }
                    return new IllegalArgumentException("Aucune inscription en attente pour cet email");
                });

        if (pending.getDateExpiration().isBefore(LocalDateTime.now())) {
            pendingRegistrationRepository.delete(pending);
            throw new IllegalArgumentException("Le code a expiré, veuillez recommencer l'inscription");
        }

        if (!pending.getCodeVerification().equals(code)) {
            throw new IllegalArgumentException("Code de vérification incorrect");
        }

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setNom(pending.getNom());
            newUser.setPrenom(pending.getPrenom());
            newUser.setEmail(pending.getEmail());
            newUser.setMotDePasse(pending.getMotDePasseHash());
            newUser.setTelephone(pending.getTelephone());
            newUser.setRole(pending.getRole());
            newUser.setActif(true);
            return userRepository.save(newUser);
        });

        pendingRegistrationRepository.delete(pending);

        if (!user.isActif()) {
            throw new IllegalArgumentException("Votre compte est désactivé. Contactez l'administrateur.");
        }

        return buildAuthResponse(user);
    }

    public RegisterResponseDTO resendCode(ResendCodeRequestDTO dto) {
        String email = normalizeEmail(dto.getEmail());
        PendingRegistration pending = pendingRegistrationRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Aucune inscription en attente pour cet email"));

        String newCode = generateCode();
        pending.setCodeVerification(newCode);
        pending.setDateExpiration(LocalDateTime.now().plusMinutes(codeExpirationMinutes));
        pendingRegistrationRepository.save(pending);

        emailService.sendVerificationCode(pending.getEmail(), pending.getPrenom(), newCode);

        return new RegisterResponseDTO("Un nouveau code a été envoyé", pending.getEmail());
    }

    public AuthResponseDTO login(LoginRequestDTO dto) {
        String email = normalizeEmail(dto.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, dto.getMotDePasse())
            );
        } catch (DisabledException e) {
            throw new IllegalArgumentException("Votre compte est désactivé. Contactez l'administrateur.");
        } catch (AuthenticationException e) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email ou mot de passe incorrect"));

        return buildAuthResponse(user);
    }

    public ForgotPasswordResponseDTO forgotPassword(ForgotPasswordRequestDTO dto) {
        User user = userRepository.findByEmail(normalizeEmail(dto.getEmail()))
                .orElseThrow(() -> new IllegalArgumentException("Aucun compte associé à cet email"));

        String code = generateCode();

        String email = normalizeEmail(dto.getEmail());
        PasswordResetRequest resetRequest = passwordResetRequestRepository.findByEmail(email)
                .orElse(new PasswordResetRequest());

        resetRequest.setEmail(email);
        resetRequest.setCodeVerification(code);
        resetRequest.setDateExpiration(LocalDateTime.now().plusMinutes(codeExpirationMinutes));

        passwordResetRequestRepository.save(resetRequest);

        emailService.sendPasswordResetCode(email, code);

        return new ForgotPasswordResponseDTO("Un code de vérification a été envoyé à votre adresse email");
    }

    public ForgotPasswordResponseDTO resetPassword(ResetPasswordRequestDTO dto) {
        String email = normalizeEmail(dto.getEmail());
        String code = dto.getCode().trim();

        PasswordResetRequest resetRequest = passwordResetRequestRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Aucune demande de réinitialisation trouvée pour cet email"));

        if (resetRequest.getDateExpiration().isBefore(LocalDateTime.now())) {
            passwordResetRequestRepository.delete(resetRequest);
            throw new IllegalArgumentException("Le code a expiré, veuillez recommencer");
        }

        if (!resetRequest.getCodeVerification().equals(code)) {
            throw new IllegalArgumentException("Code de vérification incorrect");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        user.setMotDePasse(passwordEncoder.encode(dto.getNouveauMotDePasse()));
        userRepository.save(user);

        passwordResetRequestRepository.delete(resetRequest);

        return new ForgotPasswordResponseDTO("Votre mot de passe a été réinitialisé avec succès");
    }

    private AuthResponseDTO buildAuthResponse(User user) {
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        return new AuthResponseDTO(
                token,
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getRole()
        );
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("L'email est obligatoire");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String generateCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}