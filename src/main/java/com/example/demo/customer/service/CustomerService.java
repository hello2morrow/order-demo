package com.example.demo.customer.service;

import com.example.demo.customer.model.Customer;
import java.util.List;
import java.util.Optional;

/**
 * Service layer: the published API of the customer domain.
 * Other domains may only use this interface (from their Controller layer) and the Model layer.
 */
public interface CustomerService {

    List<Customer> listCustomers();

    Optional<Customer> findCustomer(long id);

    Customer getCustomer(long id);

    Customer createCustomer(String name, String email);
}
