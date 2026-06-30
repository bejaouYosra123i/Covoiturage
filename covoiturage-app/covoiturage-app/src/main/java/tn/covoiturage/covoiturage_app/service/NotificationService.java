package tn.covoiturage.covoiturage_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.covoiturage.covoiturage_app.model.Notification;
import tn.covoiturage.covoiturage_app.model.User;
import tn.covoiturage.covoiturage_app.repository.NotificationRepository;
import tn.covoiturage.covoiturage_app.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public Notification createNotification(Long userId, String message, String type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setType(type);

        Notification saved = notificationRepository.save(notification);

        // Envoyer la notification via WebSocket en temps réel
        messagingTemplate.convertAndSendToUser(
                user.getEmail(),
                "/queue/notifications",
                saved
        );

        return saved;
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByDateCreationDesc(userId);
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification introuvable"));
        notification.setLue(true);
        notificationRepository.save(notification);
    }
}
