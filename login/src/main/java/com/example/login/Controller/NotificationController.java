package com.example.login.Controller;


import com.example.login.model.Notification;
import com.example.login.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // Send notification (e.g., from admin or system)
    @PostMapping("/notifications/send")
    public String sendNotification(@ModelAttribute Notification notification, Model model) {
        try {
            Notification sent = notificationService.sendNotification(notification);
            model.addAttribute("message", "Notification sent");
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/admin/notifications"; // Or user notifications
    }

    // View user notifications
    @GetMapping("/user/notifications")
    public String userNotifications(Model model) {
        Long userId = 1L; // From session
        Object notifications = notificationService.getUserNotifications(userId);
        long unreadCount = notificationService.getUnreadCount(userId);
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);
        return "user/notifications"; // Assume user/notifications.html or reuse admin one
    }

    // Mark as read
    @PostMapping("/notifications/{id}/read")
    public String markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/user/notifications";
    }

    // Delete notification
    @PostMapping("/notifications/{id}/delete")
    public String deleteNotification(@PathVariable Long id) {
        Long userId = 1L; // From session
        try {
            notificationService.deleteNotification(id, userId);
        } catch (RuntimeException e) {
            // Handle error (e.g., flash message)
        }
        return "redirect:/user/notifications";
    }
}

