package com.elpollon.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

// Guarda en Product.imagePath el "public_id" que devuelve Cloudinary (no la URL completa),
// para poder borrar la imagen despues usando ese mismo id.
@Service
@Primary
public class CloudinaryStorageService implements StorageService {

    private final Cloudinary cloudinary;

    public CloudinaryStorageService(
            @Value("${app.cloudinary.cloud-name}") String cloudName,
            @Value("${app.cloudinary.api-key}") String apiKey,
            @Value("${app.cloudinary.api-secret}") String apiSecret
    ) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    @Override
    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Archivo vacío");
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "elpollon/products")
            );
            String publicId = (String) result.get("public_id");
            String secureUrl = (String) result.get("secure_url");
            return new StoredFile(publicId, secureUrl);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo subir la imagen a Cloudinary", e);
        }
    }

    @Override
    public void delete(String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            cloudinary.uploader().destroy(fileName, ObjectUtils.emptyMap());
        } catch (IOException ignored) { }
    }

    @Override
    public String resolveUrl(String fileName) {
        if (fileName == null || fileName.isBlank()) return null;
        return cloudinary.url().secure(true).generate(fileName);
    }
}