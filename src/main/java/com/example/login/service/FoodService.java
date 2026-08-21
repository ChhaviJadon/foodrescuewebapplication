package com.example.login.service;

import com.example.login.dto.FoodDTO;
import com.example.login.model.Admin;
import com.example.login.model.FoodCategory;
import com.example.login.model.FoodStatus;
import com.example.login.model.Fooditem;
import com.example.login.model.Notification;
import com.example.login.model.NotificationType;
import com.example.login.model.User;
import com.example.login.repository.AdminRepository;
import com.example.login.repository.FoodRepository;
import com.example.login.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FoodService {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private AdminRepository adminRepository;

    // Handles validation, storage, and unique filename generation for uploaded images
    @Autowired
    private FileStorageService fileStorageService;

    // Needed to resolve claimant names/emails for notifications and display
    @Autowired
    private UserRepository userRepository;

    // Needed to create claim/approval/rejection notifications
    @Autowired
    private NotificationService notificationService;

    // --- 🥗 Post a new food item ---
    public Fooditem postFood(FoodDTO foodDTO) {

        if (foodDTO.getPostedBy() == null) {
            throw new SecurityException("Poster ID (postedBy) cannot be null.");
        }
        if (foodDTO.getExpiryDate() == null || foodDTO.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Food expiry date must be today or in the future.");
        }

        // Fetch Admin entity
        Long adminId = foodDTO.getPostedBy();
        Admin poster = adminRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Poster (Admin) not found with ID: " + adminId));

        // Validate category
        if (foodDTO.getCategory() == null || foodDTO.getCategory().isBlank()) {
            throw new RuntimeException("Food category is required.");
        }
        FoodCategory category;
        try {
            category = FoodCategory.valueOf(foodDTO.getCategory().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid food category: " + foodDTO.getCategory());
        }

        // Create and populate Fooditem
        Fooditem foodItem = new Fooditem();
        foodItem.setTitle(foodDTO.getTitle());
        foodItem.setDescription(foodDTO.getDescription());
        foodItem.setLocation(foodDTO.getLocation());
        foodItem.setCategory(category);

        // Safe quantity conversion
        if (foodDTO.getQuantity() != null) {
            if (foodDTO.getQuantity().compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0 ||
                    foodDTO.getQuantity().compareTo(BigDecimal.valueOf(Integer.MIN_VALUE)) < 0) {
                throw new RuntimeException("Quantity value is too large or too small.");
            }
            foodItem.setQuantity(foodDTO.getQuantity().intValue());
        } else {
            foodItem.setQuantity(null);
        }

        foodItem.setUnit(foodDTO.getUnit());
        foodItem.setExpiryDate(foodDTO.getExpiryDate());
        foodItem.setPostedBy(poster);
        foodItem.setStatus(FoodStatus.AVAILABLE);

        // --- Image handling ---
        // Validates type/size, stores the file with a unique name, and links
        // the generated filename to this food item. Image is optional —
        // if none was uploaded, images stays null/empty and the food item
        // is still saved normally.
        if (foodDTO.getImage() != null && !foodDTO.getImage().isEmpty()) {
            String storedFilename = fileStorageService.store(foodDTO.getImage());
            foodItem.setImages(List.of(storedFilename));
        }

        return foodRepository.save(foodItem);
    }

    // --- 🔹 Get all food items (Admin view) ---
    public List<Fooditem> getAllFoodItems(String location, String keyword) {
        if (location != null && !location.isEmpty()) {
            return foodRepository.findByLocationContainingIgnoreCase(location);
        }
        if (keyword != null && !keyword.isEmpty()) {
            return foodRepository.findByDescriptionContainingIgnoreCase(keyword);
        }
        return foodRepository.findAll();
    }

    public List<Fooditem> getAllActiveFoodItems() {
        return foodRepository.findAll();
    }

    // --- 🔹 User claims ---
    public List<Fooditem> getClaimsByUserId(Long userId) {
        return foodRepository.findByClaimedBy(userId);
    }

    // --- 🔹 Claim food ---
    @Transactional
    public Fooditem claimFood(Long foodId, Long userId) {
        Fooditem item = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food item not found with ID: " + foodId));

        if (item.getStatus() != FoodStatus.AVAILABLE) {
            throw new RuntimeException("Food item is no longer available");
        }

        item.setStatus(FoodStatus.CLAIMED);
        item.setClaimedBy(userId);
        item.setClaimedAt(LocalDateTime.now());
        Fooditem savedItem = foodRepository.save(item);

        // Notify the admin who posted this food item that a claim was made
        try {
            User claimant = userRepository.findById(userId).orElse(null);
            String claimantName = (claimant != null) ? claimant.getName() : ("User #" + userId);
            Admin poster = savedItem.getPostedBy();

            if (poster != null && poster.getEmail() != null) {
                Notification notification = new Notification();
                notification.setMessage("User " + claimantName + " has requested Food #" + savedItem.getId()
                        + " (" + savedItem.getTitle() + ").");
                notification.setType(NotificationType.FOOD_CLAIMED);
                notification.setRecipientUsername(poster.getEmail());
                notification.setRelatedFood(savedItem);
                notification.setUserId(userId);
                notificationService.sendNotification(notification);
            }
        } catch (Exception ignored) {
            // Notification failure should never block the claim itself
        }

        return savedItem;
    }

    // --- 🔹 Approve a claimed food item (Admin action) ---
    @Transactional
    public Fooditem approveClaim(Long foodId, Long adminId) {
        Fooditem item = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food item not found with ID: " + foodId));

        if (item.getStatus() != FoodStatus.CLAIMED) {
            throw new RuntimeException("This claim has already been processed and cannot be approved again.");
        }

        item.setStatus(FoodStatus.APPROVED);
        item.setApprovedAt(LocalDateTime.now());
        if (adminId != null) {
            adminRepository.findById(adminId).ifPresent(item::setApprovedBy);
        }
        Fooditem savedItem = foodRepository.save(item);

        // Resolve the pending claim notification(s) tied to this food item
        notificationService.resolvePendingClaimNotifications(foodId);

        // Confirm to the user that their claim was approved
        try {
            if (savedItem.getClaimedBy() != null) {
                User claimant = userRepository.findById(savedItem.getClaimedBy()).orElse(null);
                if (claimant != null && claimant.getEmail() != null) {
                    Notification confirmation = new Notification();
                    confirmation.setMessage("Your food claim for " + savedItem.getTitle() + " has been approved.");
                    confirmation.setType(NotificationType.FOOD_APPROVED);
                    confirmation.setRecipientUsername(claimant.getEmail());
                    confirmation.setRelatedFood(savedItem);
                    confirmation.setUserId(savedItem.getClaimedBy());
                    notificationService.sendNotification(confirmation);
                }
            }
        } catch (Exception ignored) {
            // Confirmation failure should never block the approval itself
        }

        return savedItem;
    }

    // --- 🔹 Reject a claimed food item (Admin action) ---
    @Transactional
    public Fooditem rejectClaim(Long foodId, Long adminId, String reason) {
        Fooditem item = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food item not found with ID: " + foodId));

        if (item.getStatus() != FoodStatus.CLAIMED) {
            throw new RuntimeException("This claim has already been processed and cannot be rejected again.");
        }
        if (reason == null || reason.isBlank()) {
            throw new RuntimeException("A rejection reason is required.");
        }

        item.setStatus(FoodStatus.REJECTED);
        item.setRejectedAt(LocalDateTime.now());
        item.setRejectionReason(reason.trim());
        if (adminId != null) {
            adminRepository.findById(adminId).ifPresent(item::setRejectedBy);
        }
        Fooditem savedItem = foodRepository.save(item);

        // Resolve the pending claim notification(s) tied to this food item
        notificationService.resolvePendingClaimNotifications(foodId);

        // Notify the user that their claim was rejected, including the reason
        try {
            if (savedItem.getClaimedBy() != null) {
                User claimant = userRepository.findById(savedItem.getClaimedBy()).orElse(null);
                if (claimant != null && claimant.getEmail() != null) {
                    Notification rejection = new Notification();
                    rejection.setMessage("Your food claim has been rejected. Reason: " + savedItem.getRejectionReason());
                    rejection.setType(NotificationType.FOOD_REJECTED);
                    rejection.setRecipientUsername(claimant.getEmail());
                    rejection.setRelatedFood(savedItem);
                    rejection.setUserId(savedItem.getClaimedBy());
                    notificationService.sendNotification(rejection);
                }
            }
        } catch (Exception ignored) {
            // Notification failure should never block the rejection itself
        }

        return savedItem;
    }

    // --- 🔹 Cancel a claim (User action — only while pending admin review) ---
    @Transactional
    public Fooditem cancelClaim(Long foodId, Long userId) {
        Fooditem item = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food item not found with ID: " + foodId));

        if (item.getClaimedBy() == null || !item.getClaimedBy().equals(userId)) {
            throw new SecurityException("You are not authorized to cancel this claim.");
        }
        if (item.getStatus() != FoodStatus.CLAIMED) {
            throw new RuntimeException("Only pending claims can be cancelled.");
        }

        item.setStatus(FoodStatus.CANCELLED);
        return foodRepository.save(item);
    }

    // --- 🔹 Update food status (used for relisting) ---
    public void updateStatus(Long foodId, FoodStatus newStatus) {
        Fooditem foodItem = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food item not found for status update."));

        foodItem.setStatus(newStatus);

        // If relisting, clear claimedBy field
        if (newStatus == FoodStatus.AVAILABLE) {
            foodItem.setClaimedBy(null);
            foodItem.setClaimedAt(null);
        }

        foodRepository.save(foodItem);
    }

    // --- 🔹 Get food by ID ---
    public Optional<Fooditem> getFoodById(Long id) {
        return foodRepository.findById(id);
    }

    // ✅ CORRECTED: Calling the new repository method
    // --- 🔹 Get available food for users ---
    public List<Fooditem> getAvailable() {
        return foodRepository.findByStatusAndExpiryDateGreaterThanEqual(FoodStatus.AVAILABLE, LocalDate.now());
    }

    // --- 🔹 Count by status ---
    public Long countByStatus(FoodStatus status) {
        return foodRepository.countByStatus(status);
    }

    // --- 🔹 Search ---
    public List<Fooditem> searchFood(String query) {
        if (query == null || query.isBlank()) return getAvailable();
        return foodRepository.findByDescriptionContainingIgnoreCaseOrLocationContainingIgnoreCase(query, query);
    }

    // --- 🔹 Available Food Page: category + keyword filtering (case-insensitive) ---
    public List<Fooditem> getAvailableFiltered(String categoryParam, String keyword) {
        FoodCategory category = null;
        if (categoryParam != null && !categoryParam.isBlank()) {
            try {
                category = FoodCategory.valueOf(categoryParam.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                category = null; // invalid/unknown category value -> treat as "All Categories"
            }
        }

        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;

        return foodRepository.findAvailableFoodFiltered(
                FoodStatus.AVAILABLE, LocalDate.now(), category, normalizedKeyword);
    }

    // --- 🔹 Admin Food Listing Review: search by name, category, donor name, or food ID (case-insensitive) ---
    public List<Fooditem> searchFoodListings(String query) {
        if (query == null || query.isBlank()) {
            return getAllFoodItems(null, null);
        }
        String trimmed = query.trim();
        Long idParam = null;
        try {
            idParam = Long.parseLong(trimmed);
        } catch (NumberFormatException ignored) {
            // Not a numeric query — id search simply won't match, which is fine
        }
        return foodRepository.searchFoodListings(trimmed, idParam);
    }

    // --- 🔹 Resolve claimant IDs to display names for the Admin review table ---
    public Map<Long, String> getClaimantNames(List<Fooditem> foods) {
        Map<Long, String> map = new HashMap<>();
        for (Fooditem f : foods) {
            Long claimantId = f.getClaimedBy();
            if (claimantId != null && !map.containsKey(claimantId)) {
                userRepository.findById(claimantId).ifPresent(u -> map.put(claimantId, u.getName()));
            }
        }
        return map;
    }
}