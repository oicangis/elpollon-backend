package com.elpollon.backend.service;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    StoredFile store(MultipartFile file);

    void delete(String fileName);

    // Dado el valor guardado en Product.imagePath, devuelve la URL publica completa
    String resolveUrl(String fileName);

    record StoredFile(String fileName, String publicUrl) {}
}