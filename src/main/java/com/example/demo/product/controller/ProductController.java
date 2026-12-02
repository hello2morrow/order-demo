package com.example.demo.product.controller;

import com.example.demo.product.model.Product;
import com.example.demo.product.model.ProductNotFoundException;
import com.example.demo.product.persistence.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Controller layer: contains the product business logic.
 * May only use the Persistence and Model layers of its own domain.
 */
@Component
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> listProducts() {
        return repository.findAll();
    }

    public Optional<Product> findProduct(long id) {
        return repository.findById(id);
    }

    public Product getProduct(long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product createProduct(String name, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be empty");
        }
        if (name.contains(",") || name.contains("\n")) {
            throw new IllegalArgumentException("name must not contain commas or line breaks");
        }
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("price must be positive");
        }
        return repository.insert(name.strip(), price);
    }
}
