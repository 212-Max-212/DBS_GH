package com.example.products;

import jakarta.validation.constraints.*;
import lombok.With;

import java.math.BigDecimal;

@With
public record Product(
        Long id,

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.00", message = "Price cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Price must have at most 2 decimal places")
        BigDecimal price,

        @Min(value = 0, message = "Stock cannot be negative")
        int stock
) {
}
