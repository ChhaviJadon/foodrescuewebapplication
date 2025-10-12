package com.example.login.Controller;



import com.example.login.model.Admin;
import com.example.login.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Admin dashboard/homepage
    @GetMapping("/admin/homepage")
    public String adminHomepage(Model model) {
        Long adminId = 1L; // From session
        Admin admin = adminService.getAdminPanel(adminId);
        model.addAttribute("admin", admin);
        // Add stats: total users, food items, etc.
        return "admin/homepage"; // Renders admin/homepage.html
    }

    // Add food (admin posts food)
    @GetMapping("/admin/addfood")
    public String showAddFoodForm() {
        return "admin/addfood"; // Renders admin/addfood.html (form for FoodItem)
    }

    @PostMapping("/admin/addfood")
    public String addFood(Model model) {
        model.addAttribute("message", "Food added successfully");
        return "redirect:/admin/homepage";
    }

    // Admin history
    @GetMapping("/admin/history")
    public String history(Model model) {
        List<Admin> history = adminService.getAdminHistory();
        model.addAttribute("history", history);
        return "admin/history"; // Renders admin/history.html
    }

    // Admin notifications
    @GetMapping("/admin/notifications")
    public String notifications(Model model) {
        // Integrate with NotificationService
        return "admin/notifications"; // Renders admin/notifications.html
    }

    // Explore (admin view of users/food)
    @GetMapping("/admin/explore")
    public String adminExplore(@RequestParam(required = false) String keyword, Model model) {
        // Use UserService or FoodService
        model.addAttribute("results", "Admin explore results");
        return "admin/explore"; // Renders admin/explore.html
    }

    // Admin settings
    @GetMapping("/admin/settings")
    public String adminSettings(Model model) {
        Long adminId = 1L; // From session
        Admin admin = adminService.getAdminPanel(adminId);
        model.addAttribute("admin", admin);
        return "admin/settings"; // Renders admin/settings.html
    }

    @PostMapping("/admin/settings")
    public String updateSettings(Admin updatedAdmin, Model model) {
        Long adminId = 1L; // From session
        try {
            Admin admin = adminService.updateSettings(adminId, updatedAdmin);
            model.addAttribute("message", "Settings updated successfully");
            model.addAttribute("admin", admin);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "admin/settings";
    }

    // About page for admin
    @GetMapping("/admin/about")
    public String adminAbout() {
        return "admin/about"; // Renders admin/about.html
    }
}

