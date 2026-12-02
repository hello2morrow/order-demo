package com.example.demo.order.model;

import java.math.BigDecimal;

/** Order entity. References customer and product by id only. */
public record Order(long id, long customerId, long productId, int quantity, BigDecimal totalPrice) {
}
