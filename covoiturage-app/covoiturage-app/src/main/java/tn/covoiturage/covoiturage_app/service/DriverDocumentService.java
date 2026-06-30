package tn.covoiturage.covoiturage_app.service;
import org.jspecify.annotations.Nullable;
import tn.covoiturage.covoiturage_app.dto.DriverDocumentRequestDTO;
import tn.covoiturage.covoiturage_app.dto.DriverDocumentResponseDTO;
import tn.covoiturage.covoiturage_app.email.EmailService;
import tn.covoiturage.covoiturage_app.model.DocumentStatus;
import tn.covoiturage.covoiturage_app.model.DriverDocument;
import tn.covoiturage.covoiturage_app.model.Role;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.DriverDocumentRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import tn.covoiturage.covoiturage_app.repository.DriverDocumentRepository;
import tn.covoiturage.covoiturage_app.model.DriverDocument;import tn.covoiturage.covoiturage_app.model.DocumentStatus;
@Service
@RequiredArgsConstructor
public class DriverDocumentService {

    private final DriverDocumentRepository driverDocumentRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public DriverDocumentResponseDTO submitDocuments(DriverDocumentRequestDTO dto) {
        User conducteur = userRepository.findById(dto.getConducteurId())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        if (conducteur.getRole() != Role.CONDUCTEUR) {
            throw new IllegalArgumentException("Seul un conducteur peut soumettre ces documents");
        }

        DriverDocument document = driverDocumentRepository.findByConducteurId(conducteur.getId())
                .orElse(new DriverDocument());

        boolean isResubmission = document.getId() != null;

        if (isResubmission && document.isComplet() && document.getStatut() != DocumentStatus.REFUSE) {
            throw new IllegalArgumentException("Un dossier complet est déjà soumis et en cours de traitement ou validé");
        }

        List<String> missingFields = getMissingFields(dto);

        document.setConducteur(conducteur);
        document.setNumeroCin(dto.getNumeroCin());
        document.setCinRectoUrl(dto.getCinRectoUrl());
        document.setCinVersoUrl(dto.getCinVersoUrl());
        document.setNumeroPermis(dto.getNumeroPermis());
        document.setPermisUrl(dto.getPermisUrl());
        document.setDateExpirationPermis(dto.getDateExpirationPermis());
        document.setNumeroAssurance(dto.getNumeroAssurance());
        document.setAssuranceUrl(dto.getAssuranceUrl());
        document.setDateExpirationAssurance(dto.getDateExpirationAssurance());
        document.setCarteGriseUrl(dto.getCarteGriseUrl());
        document.setPhotoVehiculeUrl(dto.getPhotoVehiculeUrl());
        document.setPhotoProfilUrl(dto.getPhotoProfilUrl());
        document.setCommentaireAdmin(null);
        document.setDateSoumission(LocalDateTime.now());
        document.setDateValidation(null);
        document.setStatut(DocumentStatus.EN_ATTENTE);

        if (!missingFields.isEmpty()) {
            document.setComplet(false);
            DriverDocument saved = driverDocumentRepository.save(document);

            emailService.sendDocumentsIncomplete(
                    conducteur.getEmail(), conducteur.getPrenom(), missingFields
            );

            return toResponseDTO(saved);
        }

        document.setComplet(true);
        DriverDocument saved = driverDocumentRepository.save(document);

        emailService.sendDocumentsSubmitted(conducteur.getEmail(), conducteur.getPrenom());

        return toResponseDTO(saved);
    }

    public List<DriverDocumentResponseDTO> getAllDocuments() {
        return driverDocumentRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public DriverDocumentResponseDTO validateDocuments(Long id) {
        DriverDocument document = driverDocumentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dossier introuvable"));

        document.setStatut(DocumentStatus.VALIDE);
        document.setCommentaireAdmin(null);
        document.setDateValidation(LocalDateTime.now());

        DriverDocument saved = driverDocumentRepository.save(document);

        emailService.sendDocumentsValidated(
                document.getConducteur().getEmail(), document.getConducteur().getPrenom()
        );

        return toResponseDTO(saved);
    }

    public DriverDocumentResponseDTO refuseDocuments(Long id, String commentaire) {
        DriverDocument document = driverDocumentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dossier introuvable"));

        document.setStatut(DocumentStatus.REFUSE);
        document.setCommentaireAdmin(commentaire);
        document.setDateValidation(LocalDateTime.now());

        DriverDocument saved = driverDocumentRepository.save(document);

        emailService.sendDocumentsRefused(
                document.getConducteur().getEmail(), document.getConducteur().getPrenom(), commentaire
        );

        return toResponseDTO(saved);
    }

    private DriverDocumentResponseDTO toResponseDTO(DriverDocument document) {
        return new DriverDocumentResponseDTO(
                document.getId(),
                document.getConducteur().getId(),
                document.getConducteur().getNom() + " " + document.getConducteur().getPrenom(),
                document.getNumeroCin(),
                document.getCinRectoUrl(),
                document.getCinVersoUrl(),
                document.getNumeroPermis(),
                document.getPermisUrl(),
                document.getDateExpirationPermis(),
                document.getNumeroAssurance(),
                document.getAssuranceUrl(),
                document.getDateExpirationAssurance(),
                document.getCarteGriseUrl(),
                document.getPhotoVehiculeUrl(),
                document.getPhotoProfilUrl(),
                document.getStatut(),
                document.getCommentaireAdmin(),
                document.getDateSoumission(),
                document.getDateValidation()
        );
    }
    private List<String> getMissingFields(DriverDocumentRequestDTO dto) {
        List<String> missing = new ArrayList<>();

        if (isBlank(dto.getNumeroCin())) missing.add("Numéro CIN");
        if (isBlank(dto.getCinRectoUrl())) missing.add("Photo CIN (recto)");
        if (isBlank(dto.getCinVersoUrl())) missing.add("Photo CIN (verso)");
        if (isBlank(dto.getNumeroPermis())) missing.add("Numéro de permis");
        if (isBlank(dto.getPermisUrl())) missing.add("Photo du permis");
        if (dto.getDateExpirationPermis() == null) missing.add("Date d'expiration du permis");
        if (isBlank(dto.getNumeroAssurance())) missing.add("Numéro d'assurance");
        if (isBlank(dto.getAssuranceUrl())) missing.add("Photo de l'assurance");
        if (dto.getDateExpirationAssurance() == null) missing.add("Date d'expiration de l'assurance");
        if (isBlank(dto.getCarteGriseUrl())) missing.add("Carte grise");
        if (isBlank(dto.getPhotoVehiculeUrl())) missing.add("Photo du véhicule");
        if (isBlank(dto.getPhotoProfilUrl())) missing.add("Photo de profil");

        return missing;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public DriverDocumentResponseDTO getByConducteur(Long conducteurId) {
        DriverDocument document = driverDocumentRepository.findByConducteurId(conducteurId)
                .orElseThrow(() -> new IllegalArgumentException("Aucun dossier trouvé pour ce conducteur"));
        return toResponseDTO(document);
    }
}