package com.example.login.repository;

// src/main/java/com/example/foodrescue/repository/NotificationRepository.java



import com.example.login.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Assuming Notification entity has fields like: id, message, type (e.g., "CLAIMED", "EXPIRED"), recipientUsername, isRead, createdAt
    // And recipientUsername could be for user or admin

    List<Notification> findByRecipientUsernameAndIsReadFalse(String recipientUsername);

    List<Notification> findByRecipientUsernameOrderByCreatedAtDesc(String recipientUsername);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipientUsername = :username AND n.isRead = false")
    Long getPendingNotificationsCount(@Param("username") String username);

    // For users
    @Query("SELECT n FROM Notification n WHERE n.recipientUsername = :username AND n.type = 'USER'")
    List<Notification> getUserNotifications(@Param("username") String username);

    // For admins
    @Query("SELECT n FROM Notification n WHERE n.recipientUsername = :username AND n.type = 'ADMIN'")
    List<Notification> getAdminNotifications(@Param("username") String username);

    // Mark as read
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);

    Object findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndReadFalse(Long userId);

    Optional<Notification> findByIdAndUserId(Long notificationId, Long userId);
}
