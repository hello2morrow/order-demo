package com.example.demo.customer.controller;

import com.example.demo.customer.model.Customer;
import com.example.demo.customer.model.CustomerNotFoundException;
import com.example.demo.customer.persistence.CustomerRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Controller layer: contains the customer business logic.
 * May only use the Persistence and Model layers of its own domain.
 */
@Component
public class CustomerController {

    private final CustomerRepository repository;

    public CustomerController(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> listCustomers() {
        return repository.findAll();
    }

    public Optional<Customer> findCustomer(long id) {
        return repository.findById(id);
    }

    public Customer getCustomer(long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public Customer createCustomer(String name, String email) {
        requireText(name, "name");
        requireText(email, "email");
        if (!email.contains("@")) {
            throw new IllegalArgumentException("email must contain '@'");
        }
        return repository.insert(name.strip(), email.strip());
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        if (value.contains(",") || value.contains("\n")) {
            throw new IllegalArgumentException(field + " must not contain commas or line breaks");
        }
    }
}
