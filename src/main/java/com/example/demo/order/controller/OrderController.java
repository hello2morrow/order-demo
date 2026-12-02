package com.example.demo.order.controller;

import com.example.demo.customer.model.Customer;
import com.example.demo.customer.service.CustomerService;
import com.example.demo.order.model.Order;
import com.example.demo.order.model.OrderDetails;
import com.example.demo.order.model.OrderNotFoundException;
import com.example.demo.order.persistence.OrderRepository;
import com.example.demo.product.model.Product;
import com.example.demo.product.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Controller layer: contains the order business logic.
 * <p>
 * Uses its own Persistence and Model layers. Cross-domain calls go from here to the
 * <em>Service</em> layer of the customer and product domains — never to their Controller or
 * Persistence layers.
 */
@Component
public class OrderController {

    private final OrderRepository repository;
    private final CustomerService customerService;
    private final ProductService productService;

    public OrderController(OrderRepository repository, CustomerService customerService,
            ProductService productService) {
        this.repository = repository;
        this.customerService = customerService;
        this.productService = productService;
    }

    public List<Order> listOrders() {
        return repository.findAll();
    }

    public Order getOrder(long id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    public OrderDetails getOrderDetails(long id) {
        Order order = getOrder(id);
        Customer customer = customerService.getCustomer(order.customerId());
        Product product = productService.getProduct(order.productId());
        return new OrderDetails(order, customer, product);
    }

    public Order placeOrder(long customerId, long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        customerService.findCustomer(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown customer " + customerId));
        Product product = productService.findProduct(productId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product " + productId));
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(quantity));
        return repository.insert(customerId, productId, quantity, total);
    }
}
