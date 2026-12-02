package com.example.demo.order.persistence;

import com.example.demo.order.model.Order;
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

/** Persistence layer: stores orders in {@code orders.csv}. May only use the Model layer. */
@Repository
public class OrderRepository {

    private static final String HEADER = "id,customerId,productId,quantity,totalPrice";

    private final Path file;

    public OrderRepository(@Value("${demo.data-dir}") String dataDir) {
        this.file = Path.of(dataDir, "orders.csv");
    }

    public synchronized List<Order> findAll() {
        try {
            if (!Files.exists(file)) {
                return List.of();
            }
            List<Order> result = new ArrayList<>();
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank() || line.equals(HEADER)) {
                    continue;
                }
                String[] f = line.split(",", -1);
                result.add(new Order(Long.parseLong(f[0]), Long.parseLong(f[1]), Long.parseLong(f[2]),
                        Integer.parseInt(f[3]), new BigDecimal(f[4])));
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public synchronized Optional<Order> findById(long id) {
        return findAll().stream().filter(o -> o.id() == id).findFirst();
    }

    /** Appends a new order, assigning the next free id. */
    public synchronized Order insert(long customerId, long productId, int quantity, BigDecimal totalPrice) {
        long nextId = findAll().stream().mapToLong(Order::id).max().orElse(0) + 1;
        Order order = new Order(nextId, customerId, productId, quantity, totalPrice);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            if (!Files.exists(file)) {
                Files.writeString(file, HEADER + System.lineSeparator());
            }
            Files.writeString(file, String.join(",",
                    String.valueOf(order.id()),
                    String.valueOf(order.customerId()),
                    String.valueOf(order.productId()),
                    String.valueOf(order.quantity()),
                    order.totalPrice().toPlainString()) + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return order;
    }
}
