package tn.covoiturage.covoiturage_app.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import tn.covoiturage.covoiturage_app.dto.UserRequestDTO;
import tn.covoiturage.covoiturage_app.dto.UserResponseDTO;
import tn.covoiturage.covoiturage_app.dto.UserProfileUpdateDTO;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        User user = new User();
        user.setNom(dto.getNom());
        user.setPrenom(dto.getPrenom());
        user.setEmail(dto.getEmail());
        user.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse())); // ← chiffré maintenant
        user.setTelephone(dto.getTelephone());
        user.setRole(dto.getRole());

        User savedUser = userRepository.save(user);
        return toResponseDTO(savedUser);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        return toResponseDTO(user);
    }

    public UserResponseDTO updateUserProfile(Long id, UserProfileUpdateDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        if (dto.getNom() != null) user.setNom(dto.getNom());
        if (dto.getPrenom() != null) user.setPrenom(dto.getPrenom());
        if (dto.getTelephone() != null) user.setTelephone(dto.getTelephone());
        if (dto.getPreferences() != null) user.setPreferences(dto.getPreferences());
        if (dto.getMethodePaiement() != null) user.setMethodePaiement(dto.getMethodePaiement());

        return toResponseDTO(userRepository.save(user));
    }

    public UserResponseDTO updateProfilePhoto(Long id, String photoUrl) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        
        user.setPhotoProfilUrl(photoUrl);
        return toResponseDTO(userRepository.save(user));
    }
    public UserResponseDTO updateUserStatus(Long id, boolean status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        user.setActif(status);
        return toResponseDTO(userRepository.save(user));
    }

    private UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getTelephone(),
                user.getRole(),
                user.getDateInscription(),
                user.getPhotoProfilUrl(),
                user.getPreferences(),
                user.getMethodePaiement(),
                user.isActif()
        );
    }
}