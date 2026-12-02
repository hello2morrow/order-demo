package com.example.demo.customer.service;

import com.example.demo.customer.controller.CustomerController;
import com.example.demo.customer.model.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Thin facade: all logic lives in {@link CustomerController}. */
@Service
class CustomerServiceImpl implements CustomerService {

    private final CustomerController controller;

    CustomerServiceImpl(CustomerController controller) {
        this.controller = controller;
    }

    @Override
    public List<Customer> listCustomers() {
        return controller.listCustomers();
    }

    @Override
    public Optional<Customer> findCustomer(long id) {
        return controller.findCustomer(id);
    }

    @Override
    public Customer getCustomer(long id) {
        return controller.getCustomer(id);
    }

    @Override
    public Customer createCustomer(String name, String email) {
        return controller.createCustomer(name, email);
    }
}
