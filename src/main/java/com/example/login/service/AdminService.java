package com.example.login.service;

import com.example.login.dto.AdminDTO;
import com.example.login.model.Admin;
import com.example.login.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    // Get admin panel data (e.g., summary stats)
    public Admin getAdminPanel(Long adminId) {
        Optional<Admin> admin = adminRepository.findById(adminId);
        if (admin.isPresent()) {
            // In a real app, add stats like total food items, users, etc.
            return admin.get();
        }
        throw new RuntimeException("Admin not found with ID: " + adminId);
    }

    // Add food item (delegates to FoodService, but admin-specific)
    // Note: Actual food addition is in FoodService; this could approve/flag
    public void addFoodAsAdmin(Long adminId, Long foodId) {
        // Logic to associate food with admin or approve it
        Optional<Admin> admin = adminRepository.findById(adminId);
        if (admin.isEmpty()) {
            throw new RuntimeException("Admin not found with ID: " + adminId);
        }
        // Integrate with FoodService here if needed
    }

    // View history (e.g., all activities)
    public List<Admin> getAdminHistory() {
        // Assuming history is logged in admin entity or separate log
        return adminRepository.findAll(); // Placeholder; use custom query for history
    }

    // --- Update admin profile (DTO-driven, safe partial update) ---
    @Transactional
    public Admin updateProfile(Long adminId, AdminDTO updatedAdminDTO) {
        return adminRepository.findById(adminId)
                .map(admin -> {
                    if (updatedAdminDTO.getName() != null) admin.setName(updatedAdminDTO.getName());
                    if (updatedAdminDTO.getEmail() != null) admin.setEmail(updatedAdminDTO.getEmail());
                    if (updatedAdminDTO.getPhone() != null) admin.setPhone(updatedAdminDTO.getPhone());
                    if (updatedAdminDTO.getAddress() != null) admin.setAddress(updatedAdminDTO.getAddress());
                    return adminRepository.save(admin);
                })
                .orElseThrow(() -> new RuntimeException("Admin not found with ID: " + adminId));
    }
}