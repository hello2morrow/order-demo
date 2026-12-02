package com.example.demo.product.service;

import com.example.demo.product.model.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service layer: the published API of the product domain.
 * Other domains may only use this interface (from their Controller layer) and the Model layer.
 */
public interface ProductService {

    List<Product> listProducts();

    Optional<Product> findProduct(long id);

    Product getProduct(long id);

    Product createProduct(String name, BigDecimal price);
}
