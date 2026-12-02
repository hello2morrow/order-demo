package com.example.demo.order.model;

import com.example.demo.customer.model.Customer;
import com.example.demo.product.model.Product;

/**
 * An order together with its customer and product.
 * Uses the Model layers of the customer and product domains, which is allowed.
 */
public record OrderDetails(Order order, Customer customer, Product product) {
}
