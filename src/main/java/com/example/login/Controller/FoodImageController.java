package com.example.login.Controller;

import com.example.login.exception.FileStorageException;
import com.example.login.model.Fooditem;
import com.example.login.repository.FoodRepository;
import com.example.login.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class FoodImageController {

    private final FoodRepository foodRepository;
    private final FileStorageService fileStorageService;

    public FoodImageController(FoodRepository foodRepository, FileStorageService fileStorageService) {
        this.foodRepository = foodRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/images/{id}")
    public ResponseEntity<Resource> getFoodImage(@PathVariable Long id) {
        Fooditem food = foodRepository.findById(id).orElse(null);
        if (food == null) {
            return ResponseEntity.notFound().build();
        }

        List<String> images = food.getImages();
        if (images == null || images.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String filename = images.get(0);

        try {
            Resource resource = fileStorageService.loadAsResource(filename);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, determineContentType(filename))
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                    .body(resource);
        } catch (FileStorageException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private String determineContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) return MediaType.IMAGE_PNG_VALUE;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return MediaType.IMAGE_JPEG_VALUE;
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}