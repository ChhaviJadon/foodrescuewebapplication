package com.example.login.service;


import com.example.login.model.Notification;
import com.example.login.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    // Send notification to user (e.g., new food available)
    public Notification sendNotification(Notification notification) {
        notification.setRead(false); // Default unread
        return notificationRepository.save(notification);
    }

    // Get notifications for a user
    public List<Notification> getUserNotificationService(Long userId) {
        return (List<Notification>) notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    private void IdOrderByCreatedAtDesc(Long userId) {
    }

    // Mark notification as read
    public void markAsRead(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            Notification notif = notification.get();
            notif.setRead(true);
            notificationRepository.save(notif);
        } else {
            throw new RuntimeException("Notification not found with ID: " + notificationId);
        }
    }

    // Get unread count for user
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    // Delete notification
    public void deleteNotification(Long notificationId, Long userId) {
        Optional<Notification> notification = notificationRepository.findByIdAndUserId(notificationId, userId);
        if (notification.isPresent()) {
            notificationRepository.delete(notification.get());
        } else {
            throw new RuntimeException("Notification not found or access denied");
        }
    }

    public List<Notification> getUserNotifications(Long userId) {
        return List.of();
    }
}

