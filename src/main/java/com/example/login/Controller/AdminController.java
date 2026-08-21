package com.example.login.Controller;

import com.example.login.dto.AdminDTO;
import com.example.login.dto.FoodDTO;
import com.example.login.model.Admin;
import com.example.login.model.FoodStatus;
import com.example.login.model.Fooditem;
import com.example.login.service.AdminService;
import com.example.login.service.FoodService;
import com.example.login.service.NotificationService;
import com.example.login.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final FoodService foodService;
    private final UserService userService;
    private final AdminService adminService;
    private final NotificationService notificationService;

    public AdminController(FoodService foodService, UserService userService,
                           AdminService adminService, NotificationService notificationService) {
        this.foodService = foodService;
        this.userService = userService;
        this.adminService = adminService;
        this.notificationService = notificationService;
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            String email = userDetails.getUsername();
            return userService.findIdByEmail(email);
        }
        return null;
    }

    private String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername(); // email
        }
        return null;
    }

    @GetMapping({"/homepage", "/dashboard"})
    public String adminDashboard() {
        return "admin/admin-dashboard";
    }

    // --- Food Listings Review (with optional search) ---
    @GetMapping("/explore")
    public String reviewFoodListings(@RequestParam(required = false) String query, Model model) {
        List<Fooditem> foods = (query != null && !query.isBlank())
                ? foodService.searchFoodListings(query)
                : foodService.getAllFoodItems(null, null);

        model.addAttribute("foods", foods);
        model.addAttribute("query", query);
        model.addAttribute("claimantNames", foodService.getClaimantNames(foods));
        return "admin/explore";
    }

    // --- Search endpoint (matches the search form's action) ---
    @GetMapping("/explore/search")
    public String searchFoodListings(@RequestParam(required = false) String query, Model model) {
        List<Fooditem> foods = foodService.searchFoodListings(query);
        model.addAttribute("foods", foods);
        model.addAttribute("query", query);
        model.addAttribute("claimantNames", foodService.getClaimantNames(foods));
        return "admin/explore";
    }

    @GetMapping("/history")
    public String viewHistory(Model model) {
        return "admin/history";
    }

    // --- View all notifications (real data) ---
    @GetMapping("/notifications")
    public String viewNotifications(Model model) {
        String username = getCurrentUsername();
        model.addAttribute("notifications", notificationService.getNotificationsForRecipient(username));
        model.addAttribute("unreadCount", notificationService.getUnreadCountForRecipient(username));
        return "admin/notification";
    }

    // --- Mark All As Read ---
    @PostMapping("/notifications/mark-all-read")
    public String markAllNotificationsRead(RedirectAttributes redirectAttributes) {
        try {
            notificationService.markAllAsReadForRecipient(getCurrentUsername());
            redirectAttributes.addFlashAttribute("success", "All notifications marked as read.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update notifications: " + e.getMessage());
        }
        return "redirect:/admin/notifications";
    }

    // --- View notification detail (also used by "Review Now" for non-claim notifications) ---
    @GetMapping("/notifications/view/{id}")
    public String viewNotificationDetail(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("notification", notificationService.getNotificationById(id));
            return "admin/notification-detail";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Notification not found or no longer available.");
            return "redirect:/admin/notifications";
        }
    }

    // --- Resolve a notification ---
    @PostMapping("/notifications/{id}/resolve")
    public String resolveNotification(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            notificationService.resolveNotification(id);
            redirectAttributes.addFlashAttribute("success", "Notification marked as resolved.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to resolve notification: " + e.getMessage());
        }
        return "redirect:/admin/notifications";
    }

    @GetMapping("/reports")
    public String viewReports() {
        return "admin/view-reports";
    }

    // --- Profile page (read-only view of own info) ---
    @GetMapping("/profile")
    public String adminProfile(Model model) {
        Long adminId = getCurrentUserId();
        Admin currentAdmin = adminService.getAdminPanel(adminId);
        model.addAttribute("admin", currentAdmin);
        return "admin/profile";
    }

    // --- Settings page (GET) ---
    @GetMapping("/settings")
    public String adminSettings(Model model) {
        if (!model.containsAttribute("admin")) {
            Long adminId = getCurrentUserId();
            Admin currentAdmin = adminService.getAdminPanel(adminId);

            AdminDTO adminDTO = new AdminDTO();
            adminDTO.setId(currentAdmin.getId());
            adminDTO.setName(currentAdmin.getName());
            adminDTO.setEmail(currentAdmin.getEmail());
            adminDTO.setPhone(currentAdmin.getPhone());
            adminDTO.setAddress(currentAdmin.getAddress());

            model.addAttribute("admin", adminDTO);
        }
        return "admin/settings";
    }

    // --- Update admin info (POST) ---
    @PostMapping("/settings/update-info")
    public String updateAdminInfo(@Valid @ModelAttribute("admin") AdminDTO adminDTO,
                                  BindingResult bindingResult,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/settings"; // entered data preserved via th:object binding
        }

        try {
            adminService.updateProfile(adminDTO.getId(), adminDTO);
            redirectAttributes.addFlashAttribute("success", "Profile details updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
        }

        return "redirect:/admin/settings";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        return "admin/manage-users";
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "admin/about";
    }

    @GetMapping("/addfood")
    public String postFoodPage(Model model) {
        if (!model.containsAttribute("foodDTO")) {
            model.addAttribute("foodDTO", new FoodDTO());
        }
        return "admin/addfood";
    }

    @PostMapping("/addfood")
    public String addFoodItem(@Valid @ModelAttribute("foodDTO") FoodDTO foodDTO,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("error", "Please correct the highlighted errors.");
            return "admin/addfood";
        }

        try {
            Long adminId = getCurrentUserId();
            if (adminId == null) {
                model.addAttribute("error", "User session expired or not authenticated.");
                return "admin/addfood";
            }

            foodDTO.setPostedBy(adminId);
            foodService.postFood(foodDTO);
            redirectAttributes.addFlashAttribute("success", "✅ Food item posted successfully!");
            return "redirect:/admin/explore";

        } catch (RuntimeException e) {
            model.addAttribute("error", "⚠️ Failed to save food item: " + e.getMessage());
            return "admin/addfood";
        }
    }

    // --- APPROVE a claimed food item ---
    @PostMapping("/food/status/{foodId}")
    public String updateFoodStatus(@PathVariable Long foodId,
                                   @RequestParam("action") String action,
                                   RedirectAttributes redirectAttributes) {
        try {
            if (action.equalsIgnoreCase("APPROVE") || action.equalsIgnoreCase("ACCEPT")) {
                Long adminId = getCurrentUserId();
                foodService.approveClaim(foodId, adminId);
                redirectAttributes.addFlashAttribute("success", "✅ Claim approved successfully.");

            } else if (action.equalsIgnoreCase("DECLINE")) {
                foodService.updateStatus(foodId, FoodStatus.AVAILABLE);
                redirectAttributes.addFlashAttribute("success", "❌ Claim declined. Item relisted successfully.");

            } else {
                throw new RuntimeException("Invalid action specified.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to process action: " + e.getMessage());
        }

        return "redirect:/admin/explore";
    }

    // --- 🆕 REJECT (Not Approve) a claimed food item, with mandatory reason ---
    @PostMapping("/food/reject/{foodId}")
    public String rejectFood(@PathVariable Long foodId,
                             @RequestParam("reason") String reason,
                             RedirectAttributes redirectAttributes) {
        try {
            Long adminId = getCurrentUserId();
            foodService.rejectClaim(foodId, adminId, reason);
            redirectAttributes.addFlashAttribute("success", "❌ Claim rejected and the user has been notified.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to reject claim: " + e.getMessage());
        }
        return "redirect:/admin/explore";
    }
}