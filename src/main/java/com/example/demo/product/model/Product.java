package com.example.demo.product.model;

import java.math.BigDecimal;

/** Product entity. Model layer: may be used by every layer and by other domains. */
public record Product(long id, String name, BigDecimal price) {
}
