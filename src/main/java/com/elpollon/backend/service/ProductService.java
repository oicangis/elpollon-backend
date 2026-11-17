package com.elpollon.backend.service;

import com.elpollon.backend.dto.product.ProductRequest;
import com.elpollon.backend.domain.product.Product;
import com.elpollon.backend.exception.ApiException;
import com.elpollon.backend.domain.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StorageService storageService;

    public ProductService(ProductRepository productRepository, StorageService storageService) {
        this.productRepository = productRepository;
        this.storageService = storageService;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado"));
    }

    @Transactional
    public Product create(ProductRequest req, MultipartFile image) {
        Product product = new Product();
        apply(product, req);
        if (image != null && !image.isEmpty()) {
            StorageService.StoredFile f = storageService.store(image);
            product.setImagePath(f.fileName());
        }
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductRequest req, MultipartFile image) {
        Product product = findById(id);
        apply(product, req);
        if (image != null && !image.isEmpty()) {
            storageService.delete(product.getImagePath());
            StorageService.StoredFile f = storageService.store(image);
            product.setImagePath(f.fileName());
        }
        return product;
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        storageService.delete(product.getImagePath());
        productRepository.delete(product);
    }

    private void apply(Product p, ProductRequest req) {
        p.setName(req.name());
        p.setType(req.type());
        p.setQuantity(req.quantity());
        p.setPrice(req.price());
    }
}