package com.example.login.repository;

import com.example.login.model.Notification;
import com.example.login.model.NotificationType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientUsernameAndIsReadFalse(String recipientUsername);
    List<Notification> findByRecipientUsernameOrderByCreatedAtDesc(String recipientUsername);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipientUsername = :username AND n.isRead = false")
    Long getPendingNotificationsCount(@Param("username") String username);

    // Filter by actual enum types
    List<Notification> findByRecipientUsernameAndTypeOrderByCreatedAtDesc(String username, NotificationType type);

    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);

    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.recipientUsername = :username")
    void markAllAsRead(@Param("username") String username);

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserIdAndIsReadFalse(Long userId);
    Optional<Notification> findByIdAndUserId(Long notificationId, Long userId);

    // 🆕 Admin flow — count unread by recipient username (email)
    long countByRecipientUsernameAndIsReadFalse(String recipientUsername);

    // 🆕 Find pending claim notifications tied to a specific food item (for auto-resolve on approval)
    List<Notification> findByRelatedFood_IdAndTypeAndStatus(Long foodId, NotificationType type, String status);
}