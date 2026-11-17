package com.elpollon.backend.controller;

import com.elpollon.backend.domain.product.Product;
import com.elpollon.backend.dto.product.ProductRequest;
import com.elpollon.backend.dto.product.ProductResponse;
import com.elpollon.backend.service.ProductService;
import com.elpollon.backend.service.StorageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final StorageService storageService;

    public ProductController(ProductService productService, StorageService storageService) {
        this.productService = productService;
        this.storageService = storageService;
    }

    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return toResponse(productService.findById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> create(
            @Valid @ModelAttribute ProductRequest req,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Product product = productService.create(req, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(product));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse update(
            @PathVariable Long id,
            @Valid @ModelAttribute ProductRequest req,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        return toResponse(productService.update(id, req, image));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ProductResponse toResponse(Product p) {
        String url = storageService.resolveUrl(p.getImagePath());
        return new ProductResponse(p.getId(), p.getName(), p.getType(),
                p.getQuantity(), p.getPrice(), url);
    }
}