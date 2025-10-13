package com.example.login.Controller;



import com.example.login.dto.userDTO;
import com.example.login.dto.adminDTO;
import com.example.login.model.User;
import com.example.login.model.Admin;
import com.example.login.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    // Role selection page (initial landing after app start)
    @GetMapping("/")
    public String roleSelection() {
        return "role-selection"; // Renders role-selection.html
    }

    // User signup
    @GetMapping("/user/signup")
    public String showUserSignupForm(Model model) {
        model.addAttribute("userDTO", new userDTO());
        return "user/signup"; // Renders user/signup.html
    }

    @PostMapping("/user/signup")
    public String signupUser (@ModelAttribute userDTO userDTO, Model model) {
        try {
            User user = authService.signupUser (userDTO);
            model.addAttribute("message", "Signup successful! Please login.");
            return "user/login"; // Redirect to login after signup
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "user/signup";
        }
    }

    // User login
    @GetMapping("/user/login")
    public String showUserLoginForm() {
        return "user/login"; // Renders user/login.html
    }

    @PostMapping("/user/login")
    public String loginUser (@RequestParam String email, @RequestParam String password, Model model) {
        Optional<User> user = authService.loginUser (email, password);
        if (user.isPresent()) {
            // In real app, set session: session.setAttribute("userId", user.get().getId());
            model.addAttribute("user", user.get());
            return "redirect:/user/home"; // Redirect to user dashboard
        } else {
            model.addAttribute("error", "Invalid credentials");
            return "user/login";
        }
    }

    // Admin signup
    @GetMapping("/admin/signup")
    public String showAdminSignupForm(Model model) {
        model.addAttribute("adminDTO", new adminDTO());
        return "admin/signup"; // Renders admin/signup.html
    }

    @PostMapping("/admin/signup")
    public String signupAdmin(@ModelAttribute adminDTO adminDTO, Model model) {
        try {
            Admin admin = authService.signupAdmin(adminDTO);
            model.addAttribute("message", "Admin signup successful! Please login.");
            return "admin/login"; // Redirect to admin login
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/signup";
        }
    }

    // Admin login
    @GetMapping("/admin/login")
    public String showAdminLoginForm() {
        return "admin/login"; // Renders admin/login.html
    }

    @PostMapping("/admin/login")
    public String loginAdmin(@RequestParam String email, @RequestParam String password, Model model) {
        Optional<Admin> admin = authService.loginAdmin(email, password);
        if (admin.isPresent()) {
            // In real app, set session: session.setAttribute("adminId", admin.get().getId());
            model.addAttribute("admin", admin.get());
            return "redirect:/admin/homepage"; // Redirect to admin dashboard
        } else {
            model.addAttribute("error", "Invalid credentials");
            return "admin/login";
        }
    }

    // Logout (common for both)
    @GetMapping("/logout")
    public String logout() {
        // In real app, invalidate session
        return "redirect:/"; // Back to role selection
    }
}

