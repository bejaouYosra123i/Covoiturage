package tn.covoiturage.covoiturage_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.covoiturage.covoiturage_app.model.ChatMessage;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT m FROM ChatMessage m WHERE m.trip.id = :tripId AND " +
           "((m.sender.id = :userId1 AND m.receiver.id = :userId2) OR " +
           "(m.sender.id = :userId2 AND m.receiver.id = :userId1)) ORDER BY m.timestamp ASC")
    List<ChatMessage> findConversation(@Param("tripId") Long tripId,
                                       @Param("userId1") Long userId1,
                                       @Param("userId2") Long userId2);

    /**
     * Retourne le dernier message de chaque conversation de l'utilisateur
     * (regroupé par trajet + interlocuteur)
     */
    @Query("SELECT m FROM ChatMessage m WHERE " +
           "(m.sender.id = :userId OR m.receiver.id = :userId) AND " +
           "m.timestamp = (SELECT MAX(m2.timestamp) FROM ChatMessage m2 WHERE " +
           "  m2.trip.id = m.trip.id AND " +
           "  ((m2.sender.id = m.sender.id AND m2.receiver.id = m.receiver.id) OR " +
           "   (m2.sender.id = m.receiver.id AND m2.receiver.id = m.sender.id))) " +
           "ORDER BY m.timestamp DESC")
    List<ChatMessage> findLastMessagePerConversation(@Param("userId") Long userId);

    /**
     * Compte les messages non lus pour un utilisateur donné
     */
    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.receiver.id = :userId AND m.lu = false")
    long countUnreadMessages(@Param("userId") Long userId);

    /**
     * Marque comme lus tous les messages d'une conversation
     */
    @Modifying
    @Query("UPDATE ChatMessage m SET m.lu = true WHERE m.trip.id = :tripId " +
           "AND m.receiver.id = :userId AND m.lu = false")
    void markConversationAsRead(@Param("tripId") Long tripId, @Param("userId") Long userId);
}

