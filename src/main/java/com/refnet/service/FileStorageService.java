package com.refnet.service;

import com.refnet.exception.BadRequestException;
import com.refnet.exception.UnauthorizedException;
import com.refnet.model.SeekerProfile;
import com.refnet.model.User;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final SeekerProfileService seekerProfileService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new BadRequestException("Could not create upload directory");
        }
    }

    public String storeResume(User user, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String filename = UUID.randomUUID() + extension;

        try {
            Path targetLocation = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            seekerProfileService.updateResumePath(user, filename);
            return filename;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file");
        }
    }

    public Resource loadFileAsResource(User user, String filename) {
        SeekerProfile profile = seekerProfileService.getProfileEntity(user);

        if (profile.getResumePath() == null || !profile.getResumePath().equals(filename)) {
            throw new UnauthorizedException("You do not have access to this file");
        }

        try {
            Path filePath = uploadPath.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                throw new BadRequestException("File not found");
            }

            return resource;
        } catch (MalformedURLException e) {
            throw new BadRequestException("File not found");
        }
    }
}
