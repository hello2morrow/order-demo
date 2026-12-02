package com.example.demo.customer.persistence;

import com.example.demo.customer.model.Customer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

/** Persistence layer: stores customers in {@code customers.csv}. May only use the Model layer. */
@Repository
public class CustomerRepository {

    private static final String HEADER = "id,name,email";

    private final Path file;

    public CustomerRepository(@Value("${demo.data-dir}") String dataDir) {
        this.file = Path.of(dataDir, "customers.csv");
    }

    public synchronized List<Customer> findAll() {
        try {
            if (!Files.exists(file)) {
                return List.of();
            }
            List<Customer> result = new ArrayList<>();
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank() || line.equals(HEADER)) {
                    continue;
                }
                String[] f = line.split(",", -1);
                result.add(new Customer(Long.parseLong(f[0]), f[1], f[2]));
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public synchronized Optional<Customer> findById(long id) {
        return findAll().stream().filter(c -> c.id() == id).findFirst();
    }

    /** Appends a new customer, assigning the next free id. */
    public synchronized Customer insert(String name, String email) {
        long nextId = findAll().stream().mapToLong(Customer::id).max().orElse(0) + 1;
        Customer customer = new Customer(nextId, name, email);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            if (!Files.exists(file)) {
                Files.writeString(file, HEADER + System.lineSeparator());
            }
            Files.writeString(file, String.join(",", String.valueOf(customer.id()), customer.name(), customer.email())
                    + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return customer;
    }
}
