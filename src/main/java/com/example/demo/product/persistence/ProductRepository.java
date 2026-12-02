package com.example.demo.product.persistence;

import com.example.demo.product.model.Product;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

/** Persistence layer: stores products in {@code products.csv}. May only use the Model layer. */
@Repository
public class ProductRepository {

    private static final String HEADER = "id,name,price";

    private final Path file;

    public ProductRepository(@Value("${demo.data-dir}") String dataDir) {
        this.file = Path.of(dataDir, "products.csv");
    }

    public synchronized List<Product> findAll() {
        try {
            if (!Files.exists(file)) {
                return List.of();
            }
            List<Product> result = new ArrayList<>();
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank() || line.equals(HEADER)) {
                    continue;
                }
                String[] f = line.split(",", -1);
                result.add(new Product(Long.parseLong(f[0]), f[1], new BigDecimal(f[2])));
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public synchronized Optional<Product> findById(long id) {
        return findAll().stream().filter(p -> p.id() == id).findFirst();
    }

    /** Appends a new product, assigning the next free id. */
    public synchronized Product insert(String name, BigDecimal price) {
        long nextId = findAll().stream().mapToLong(Product::id).max().orElse(0) + 1;
        Product product = new Product(nextId, name, price);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            if (!Files.exists(file)) {
                Files.writeString(file, HEADER + System.lineSeparator());
            }
            Files.writeString(file, String.join(",", String.valueOf(product.id()), product.name(),
                    product.price().toPlainString()) + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return product;
    }
}
