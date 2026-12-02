package com.example.demo.customer.model;

/** Customer entity. Model layer: may be used by every layer and by other domains. */
public record Customer(long id, String name, String email) {
}
