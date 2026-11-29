package com.example.products;

import lombok.With;

import java.math.BigDecimal;

@With
public record Product(
        Long id,
        String name,
        BigDecimal price,
        int stock
) {
}
