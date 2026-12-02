package com.example.demo.customer.model;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(long id) {
        super("Customer " + id + " not found");
    }
}
