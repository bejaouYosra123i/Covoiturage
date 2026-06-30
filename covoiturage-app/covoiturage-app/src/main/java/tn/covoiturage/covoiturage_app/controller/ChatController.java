package tn.covoiturage.covoiturage_app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tn.covoiturage.covoiturage_app.dto.ChatMessageDTO;
import tn.covoiturage.covoiturage_app.model.ChatMessage;
import tn.covoiturage.covoiturage_app.model.Trip;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.ChatMessageRepository;
import tn.covoiturage.covoiturage_app.repository.TripRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import tn.covoiturage.covoiturage_app.security.CustomUserDetails;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatMessageRepository chatMessageRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageDTO chatMessageDTO) {
        Trip trip = tripRepository.findById(chatMessageDTO.getTripId())
                .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable"));
        User sender = userRepository.findById(chatMessageDTO.getSenderId())
                .orElseThrow(() -> new IllegalArgumentException("Expéditeur introuvable"));
        User receiver = userRepository.findById(chatMessageDTO.getReceiverId())
                .orElseThrow(() -> new IllegalArgumentException("Destinataire introuvable"));

        ChatMessage message = new ChatMessage();
        message.setTrip(trip);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(chatMessageDTO.getContent());

        ChatMessage saved = chatMessageRepository.save(message);

        ChatMessageDTO responseDto = new ChatMessageDTO(
                saved.getId(),
                trip.getId(),
                sender.getId(),
                sender.getPrenom() + " " + sender.getNom(),
                receiver.getId(),
                saved.getContent(),
                saved.getTimestamp()
        );

        // Envoyer au destinataire spécifique sur son canal /queue/messages
        messagingTemplate.convertAndSendToUser(
                receiver.getEmail(),
                "/queue/messages",
                responseDto
        );
        
        // Aussi renvoyer à l'expéditeur pour confirmation (optionnel, dépend du frontend)
        messagingTemplate.convertAndSendToUser(
                sender.getEmail(),
                "/queue/messages",
                responseDto
        );
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/chat/history/{tripId}/{otherUserId}")
    public ResponseEntity<List<ChatMessageDTO>> getChatHistory(
            @PathVariable Long tripId,
            @PathVariable Long otherUserId
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        Long currentUserId = userDetails.getUser().getId();

        List<ChatMessageDTO> history = chatMessageRepository.findConversation(tripId, currentUserId, otherUserId)
                .stream().map(m -> new ChatMessageDTO(
                        m.getId(),
                        m.getTrip().getId(),
                        m.getSender().getId(),
                        m.getSender().getPrenom() + " " + m.getSender().getNom(),
                        m.getReceiver().getId(),
                        m.getContent(),
                        m.getTimestamp()
                )).toList();

        return ResponseEntity.ok(history);
    }

    /**
     * Liste toutes les conversations de l'utilisateur connecté
     * (dernier message de chaque conversation)
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/chat/conversations")
    @Transactional(readOnly = true)
    public ResponseEntity<List<ChatMessageDTO>> getConversations() {
        Long currentUserId = getCurrentUserId();

        List<ChatMessageDTO> conversations = chatMessageRepository
                .findLastMessagePerConversation(currentUserId)
                .stream()
                .map(m -> new ChatMessageDTO(
                        m.getId(),
                        m.getTrip().getId(),
                        m.getSender().getId(),
                        m.getSender().getPrenom() + " " + m.getSender().getNom(),
                        m.getReceiver().getId(),
                        m.getContent(),
                        m.getTimestamp()
                )).toList();

        return ResponseEntity.ok(conversations);
    }

    /**
     * Nombre de messages non lus pour l'utilisateur connecté
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/chat/unread")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        Long currentUserId = getCurrentUserId();
        long count = chatMessageRepository.countUnreadMessages(currentUserId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    /**
     * Marque une conversation comme lue
     */
    @PreAuthorize("isAuthenticated()")
    @Transactional
    @PutMapping("/api/chat/read/{tripId}")
    public ResponseEntity<Void> markAsRead(@PathVariable Long tripId) {
        Long currentUserId = getCurrentUserId();
        chatMessageRepository.markConversationAsRead(tripId, currentUserId);
        return ResponseEntity.ok().build();
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        return userDetails.getUser().getId();
    }
}
