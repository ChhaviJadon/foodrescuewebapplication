package com.example.login.Controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RoleSelectionController {

    @GetMapping("/start")
    public String startPage() {
        return "role-select"; // initial page
    }

    @GetMapping("/login/user")
    public String userLogin() {
        return "user-login";
    }

    @GetMapping("/login/admin")
    public String adminLogin() {
        return "admin-login";
    }

    @GetMapping("/register/user")
    public String userRegister() {
        return "user-register";
    }

    @GetMapping("/register/admin")
    public String adminRegister() {
        return "admin-register";
    }
}
