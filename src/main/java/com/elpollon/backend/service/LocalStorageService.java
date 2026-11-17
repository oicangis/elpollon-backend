package com.elpollon.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    private final Path root;
    private final String publicBaseUrl;

    public LocalStorageService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            @Value("${app.upload.public-base-url:/uploads}") String publicBaseUrl
    ) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl;
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear el directorio de uploads", e);
        }
    }

    @Override
    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Archivo vacío");
        }
        String fileName = UUID.randomUUID() + extensionOf(file.getOriginalFilename());
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la imagen", e);
        }
        return new StoredFile(fileName, publicBaseUrl + "/" + fileName);
    }

    @Override
    public void delete(String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            Files.deleteIfExists(root.resolve(fileName));
        } catch (IOException ignored) { }
    }

    @Override
    public String resolveUrl(String fileName) {
        if (fileName == null || fileName.isBlank()) return null;
        return publicBaseUrl + "/" + fileName;
    }

    private String extensionOf(String original) {
        if (original == null) return "";
        int i = original.lastIndexOf('.');
        return i >= 0 ? original.substring(i).toLowerCase() : "";
    }
}