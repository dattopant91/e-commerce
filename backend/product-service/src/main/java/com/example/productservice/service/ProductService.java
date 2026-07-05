package com.example.productservice.service;

import com.example.productservice.model.Product;
import com.example.productservice.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @PostConstruct
    public void initProducts() {
        if (productRepository.count() == 0) {
            productRepository.save(new Product(null, "Quantum Watch", "Next-gen smart wearable", new BigDecimal("299.99"), "Electronics", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500", 15, "admin", "APPROVED"));
            productRepository.save(new Product(null, "Aero-Mesh Sneakers", "Hyper-breathable sports footwear", new BigDecimal("120.00"), "Footwear", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500", 42, "admin", "APPROVED"));
            productRepository.save(new Product(null, "Luna Headset", "Active noise cancelling wireless audio", new BigDecimal("199.99"), "Audio", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500", 8, "admin", "APPROVED"));
            productRepository.save(new Product(null, "Pro DSLR Camera", "Ultra-high resolution professional camera", new BigDecimal("1249.99"), "Camera", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=500", 5, "admin", "APPROVED"));
        }
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByCreatedBy(String createdBy) {
        return productRepository.findByCreatedBy(createdBy);
    }

    public List<Product> getProductsByStatus(String status) {
        return productRepository.findByStatus(status);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product details) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
        product.setName(details.getName());
        product.setDescription(details.getDescription());
        product.setPrice(details.getPrice());
        product.setCategory(details.getCategory());
        product.setImageUrl(details.getImageUrl());
        product.setStock(details.getStock());
        product.setCreatedBy(details.getCreatedBy());
        product.setStatus(details.getStatus());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
