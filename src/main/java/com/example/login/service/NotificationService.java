package com.example.login.service;

import com.example.login.model.Notification;
import com.example.login.model.NotificationType;
import com.example.login.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    // 1️⃣ Send notification to user (default unread)
    public Notification sendNotification(Notification notification) {
        notification.setRead(false);
        return notificationRepository.save(notification);
    }

    // 2️⃣ Get all notifications for a user (sorted by created date desc)
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // 3️⃣ Mark notification as read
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

    // 4️⃣ Get unread count for user
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    // 5️⃣ Delete notification (only if it belongs to user)
    public void deleteNotification(Long notificationId, Long userId) {
        Optional<Notification> notification = notificationRepository.findByIdAndUserId(notificationId, userId);
        if (notification.isPresent()) {
            notificationRepository.delete(notification.get());
        } else {
            throw new RuntimeException("Notification not found or access denied");
        }
    }

    // ===================== ADMIN FLOW (recipientUsername-based) =====================

    // 6️⃣ Get all notifications for a recipient (admin flow — by username/email)
    public List<Notification> getNotificationsForRecipient(String recipientUsername) {
        return notificationRepository.findByRecipientUsernameOrderByCreatedAtDesc(recipientUsername);
    }

    // 7️⃣ Get unread count for a recipient (admin flow)
    public long getUnreadCountForRecipient(String recipientUsername) {
        return notificationRepository.countByRecipientUsernameAndIsReadFalse(recipientUsername);
    }

    // 8️⃣ Mark all notifications as read for a recipient (admin flow)
    @Transactional
    public void markAllAsReadForRecipient(String recipientUsername) {
        notificationRepository.markAllAsRead(recipientUsername);
    }

    // 9️⃣ Get single notification by ID — used for the detail/view page
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with ID: " + id));
    }

    // 🔟 Mark a notification as RESOLVED
    public Notification resolveNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with ID: " + id));
        notification.setStatus("RESOLVED");
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    // 🆕 Resolve all pending FOOD_CLAIMED notifications tied to a specific food item (auto-triggered by approval)
    @Transactional
    public void resolvePendingClaimNotifications(Long foodId) {
        List<Notification> pending = notificationRepository
                .findByRelatedFood_IdAndTypeAndStatus(foodId, NotificationType.FOOD_CLAIMED, "PENDING");
        for (Notification n : pending) {
            n.setStatus("RESOLVED");
            n.setRead(true);
        }
        notificationRepository.saveAll(pending);
    }
}