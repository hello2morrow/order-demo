package com.example.demo.product.service;

import com.example.demo.product.controller.ProductController;
import com.example.demo.product.model.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Thin facade: all logic lives in {@link ProductController}. */
@Service
class ProductServiceImpl implements ProductService {

    private final ProductController controller;

    ProductServiceImpl(ProductController controller) {
        this.controller = controller;
    }

    @Override
    public List<Product> listProducts() {
        return controller.listProducts();
    }

    @Override
    public Optional<Product> findProduct(long id) {
        return controller.findProduct(id);
    }

    @Override
    public Product getProduct(long id) {
        return controller.getProduct(id);
    }

    @Override
    public Product createProduct(String name, BigDecimal price) {
        return controller.createProduct(name, price);
    }
}
