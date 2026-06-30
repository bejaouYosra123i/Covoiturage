package tn.covoiturage.covoiturage_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.covoiturage.covoiturage_app.dto.ReclamationRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ReclamationResponseDTO;
import tn.covoiturage.covoiturage_app.model.Reclamation;
import tn.covoiturage.covoiturage_app.model.ReclamationStatus;
import tn.covoiturage.covoiturage_app.model.Trip;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.ReclamationRepository;
import tn.covoiturage.covoiturage_app.repository.TripRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReclamationService {

    private final ReclamationRepository reclamationRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;

    @Transactional
    public ReclamationResponseDTO submitReclamation(ReclamationRequestDTO dto) {
        User plaignant = userRepository.findById(dto.getPlaignantId())
                .orElseThrow(() -> new IllegalArgumentException("Plaignant introuvable"));
        User concerne = userRepository.findById(dto.getConcerneId())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur concerné introuvable"));

        Trip trajet = null;
        if (dto.getTrajetId() != null) {
            trajet = tripRepository.findById(dto.getTrajetId())
                    .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable"));
        }

        Reclamation reclamation = new Reclamation();
        reclamation.setPlaignant(plaignant);
        reclamation.setConcerne(concerne);
        reclamation.setTrajet(trajet);
        reclamation.setMotif(dto.getMotif());
        reclamation.setDescription(dto.getDescription());
        reclamation.setStatut(ReclamationStatus.EN_ATTENTE);
        reclamation.setDateCreation(LocalDateTime.now());

        return toResponseDTO(reclamationRepository.save(reclamation));
    }

    public List<ReclamationResponseDTO> getAllReclamations() {
        return reclamationRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReclamationResponseDTO resolveReclamation(Long id) {
        Reclamation reclamation = reclamationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Réclamation introuvable"));

        reclamation.setStatut(ReclamationStatus.TRAITEE);
        reclamation.setDateTraitement(LocalDateTime.now());

        return toResponseDTO(reclamationRepository.save(reclamation));
    }

    private ReclamationResponseDTO toResponseDTO(Reclamation reclamation) {
        return new ReclamationResponseDTO(
                reclamation.getId(),
                reclamation.getPlaignant().getId(),
                reclamation.getPlaignant().getNom() + " " + reclamation.getPlaignant().getPrenom(),
                reclamation.getConcerne().getId(),
                reclamation.getConcerne().getNom() + " " + reclamation.getConcerne().getPrenom(),
                reclamation.getTrajet() != null ? reclamation.getTrajet().getId() : null,
                reclamation.getMotif(),
                reclamation.getDescription(),
                reclamation.getStatut(),
                reclamation.getDateCreation(),
                reclamation.getDateTraitement()
        );
    }
}
