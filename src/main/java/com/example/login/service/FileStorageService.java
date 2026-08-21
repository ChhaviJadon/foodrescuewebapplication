package com.example.login.service;

import com.example.login.exception.FileStorageException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload.dir:uploads/food-images}")
    private String uploadDir;

    private Path storageLocation;

    private static final List<String> ALLOWED_CONTENT_TYPES =
            List.of("image/jpeg", "image/png", "image/jpg");
    private static final List<String> ALLOWED_EXTENSIONS =
            List.of("jpg", "jpeg", "png");
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5 MB

    @PostConstruct
    public void init() {
        this.storageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(storageLocation);
        } catch (IOException e) {
            throw new FileStorageException("Could not create upload directory: " + uploadDir, e);
        }
    }

    /**
     * Validates and stores a food image. Returns the unique generated filename
     * (NOT the original name) so it can be saved on the Fooditem entity.
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Cannot store an empty file.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileStorageException("Image exceeds the maximum allowed size of 5 MB.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new FileStorageException("Only JPG, JPEG, and PNG images are allowed.");
        }

        String originalFilename =
                StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");

        if (originalFilename.contains("..")) {
            throw new FileStorageException("Invalid file path sequence in filename: " + originalFilename);
        }

        String extension = getExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new FileStorageException("Only .jpg, .jpeg, and .png files are allowed.");
        }

        // Unique filename prevents overwriting/duplicate-name collisions
        String uniqueFilename = UUID.randomUUID() + "." + extension;

        try {
            Path targetLocation = storageLocation.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation);
            return uniqueFilename;
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file " + uniqueFilename, e);
        }
    }

    public Resource loadAsResource(String filename) {
        try {
            Path filePath = storageLocation.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new FileStorageException("File not found: " + filename);
        } catch (MalformedURLException e) {
            throw new FileStorageException("File not found: " + filename, e);
        }
    }

    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex == -1) ? "" : filename.substring(dotIndex + 1);
    }
}