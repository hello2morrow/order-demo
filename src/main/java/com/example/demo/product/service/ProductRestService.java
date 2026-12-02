package com.example.demo.product.service;

import com.example.demo.product.model.Product;
import com.example.demo.product.model.ProductNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint of the product domain (Service layer). Delegates to {@link ProductService}. */
@RestController
@RequestMapping("/api/products")
class ProductRestService {

    record CreateProductRequest(String name, BigDecimal price) {
    }

    private final ProductService service;

    ProductRestService(ProductService service) {
        this.service = service;
    }

    @GetMapping
    List<Product> list() {
        return service.listProducts();
    }

    @GetMapping("/{id}")
    Product get(@PathVariable long id) {
        return service.getProduct(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Product create(@RequestBody CreateProductRequest request) {
        return service.createProduct(request.name(), request.price());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String notFound(ProductNotFoundException e) {
        return e.getMessage();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String badRequest(IllegalArgumentException e) {
        return e.getMessage();
    }
}
