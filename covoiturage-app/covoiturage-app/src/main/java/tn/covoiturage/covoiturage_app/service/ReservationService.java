package tn.covoiturage.covoiturage_app.service;
import tn.covoiturage.covoiturage_app.dto.ReservationRequestDTO;
import tn.covoiturage.covoiturage_app.dto.ReservationResponseDTO;
import tn.covoiturage.covoiturage_app.model.*;
import tn.covoiturage.covoiturage_app.repository.ReservationRepository;
import tn.covoiturage.covoiturage_app.repository.TripRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import tn.covoiturage.covoiturage_app.email.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO dto) {
        Trip trip = tripRepository.findById(dto.getTripId())
                .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable"));

        User passager = userRepository.findById(dto.getPassagerId())
                .orElseThrow(() -> new IllegalArgumentException("Passager introuvable"));

        if (trip.getConducteur().getId().equals(passager.getId())) {
            throw new IllegalArgumentException("Le conducteur ne peut pas réserver son propre trajet");
        }

        if (trip.getStatut() != TripStatus.PLANIFIE) {
            throw new IllegalArgumentException("Ce trajet n'est plus disponible à la réservation");
        }

        if (reservationRepository.existsByTripIdAndPassagerIdAndStatut(
                trip.getId(), passager.getId(), ReservationStatus.CONFIRMEE)) {
            throw new IllegalArgumentException("Vous avez déjà une réservation sur ce trajet");
        }

        if (dto.getNombrePlaces() > trip.getPlacesDisponibles()) {
            throw new IllegalArgumentException("Pas assez de places disponibles");
        }

        BigDecimal prixTotal = trip.getPrixParPlace().multiply(BigDecimal.valueOf(dto.getNombrePlaces()));

        Reservation reservation = new Reservation();
        reservation.setTrip(trip);
        reservation.setPassager(passager);
        reservation.setNombrePlaces(dto.getNombrePlaces());
        reservation.setPrixTotal(prixTotal);
        reservation.setStatut(ReservationStatus.CONFIRMEE);

        Reservation saved = reservationRepository.save(reservation);

        trip.setPlacesDisponibles(trip.getPlacesDisponibles() - dto.getNombrePlaces());
        tripRepository.save(trip);

        // Envoi d'email au passager
        String sujetPassager = "Confirmation de votre réservation WayShare";
        String messagePassager = String.format("Bonjour %s,\n\nVotre réservation pour le trajet %s - %s le %s a été confirmée.\nNombre de places : %d\nPrix total : %s TND\n\nMerci de faire confiance à WayShare !",
                passager.getPrenom(), trip.getVilleDepart(), trip.getVilleArrivee(), trip.getDateDepart(), dto.getNombrePlaces(), prixTotal);
        emailService.sendSimpleMessage(passager.getEmail(), sujetPassager, messagePassager);

        // Envoi de notification in-app au conducteur
        String messageConducteur = String.format("Nouvelle réservation : %s %s a réservé %d place(s) pour votre trajet %s - %s.",
                passager.getPrenom(), passager.getNom(), dto.getNombrePlaces(), trip.getVilleDepart(), trip.getVilleArrivee());
        notificationService.createNotification(trip.getConducteur().getId(), messageConducteur, "RESERVATION");

        // Envoi d'email au conducteur
        String sujetConducteur = "Nouvelle réservation sur votre trajet WayShare";
        emailService.sendSimpleMessage(trip.getConducteur().getEmail(), sujetConducteur, messageConducteur);

        return toResponseDTO(saved);
    }

    public List<ReservationResponseDTO> getByPassager(Long passagerId) {
        return reservationRepository.findByPassagerId(passagerId)
                .stream().map(this::toResponseDTO).toList();
    }

    public List<ReservationResponseDTO> getByTrip(Long tripId) {
        return reservationRepository.findByTripId(tripId)
                .stream().map(this::toResponseDTO).toList();
    }

    @Transactional
    public ReservationResponseDTO cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Réservation introuvable"));

        if (reservation.getStatut() == ReservationStatus.ANNULEE) {
            throw new IllegalArgumentException("Cette réservation est déjà annulée");
        }

        reservation.setStatut(ReservationStatus.ANNULEE);
        reservationRepository.save(reservation);

        Trip trip = reservation.getTrip();
        trip.setPlacesDisponibles(trip.getPlacesDisponibles() + reservation.getNombrePlaces());
        tripRepository.save(trip);

        // Envoi de notification in-app au conducteur
        String messageConducteur = String.format("Annulation : %s %s a annulé sa réservation de %d place(s) pour votre trajet %s - %s.",
                reservation.getPassager().getPrenom(), reservation.getPassager().getNom(), reservation.getNombrePlaces(), trip.getVilleDepart(), trip.getVilleArrivee());
        notificationService.createNotification(trip.getConducteur().getId(), messageConducteur, "ANNULATION");
        emailService.sendSimpleMessage(trip.getConducteur().getEmail(), "Annulation de réservation WayShare", messageConducteur);

        // Envoi de notification in-app au passager
        String messagePassager = String.format("Votre réservation pour le trajet %s - %s a bien été annulée.", trip.getVilleDepart(), trip.getVilleArrivee());
        notificationService.createNotification(reservation.getPassager().getId(), messagePassager, "ANNULATION");
        emailService.sendSimpleMessage(reservation.getPassager().getEmail(), "Confirmation d'annulation WayShare", messagePassager);

        return toResponseDTO(reservation);
    }

    private ReservationResponseDTO toResponseDTO(Reservation reservation) {
        return new ReservationResponseDTO(
                reservation.getId(),
                reservation.getTrip().getId(),
                reservation.getTrip().getVilleDepart(),
                reservation.getTrip().getVilleArrivee(),
                reservation.getTrip().getDateDepart(),
                reservation.getPassager().getId(),
                reservation.getPassager().getNom() + " " + reservation.getPassager().getPrenom(),
                reservation.getNombrePlaces(),
                reservation.getPrixTotal(),
                reservation.getStatut(),
                reservation.getDateReservation(),
                reservation.getTrip().getConducteur().getId(),
                reservation.getTrip().getConducteur().getPrenom() + " " + reservation.getTrip().getConducteur().getNom()
        );
    }
}