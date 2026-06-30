package tn.covoiturage.covoiturage_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.covoiturage.covoiturage_app.model.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByDateCreationDesc(Long userId);
    List<Notification> findByUserIdAndLueFalse(Long userId);
}
