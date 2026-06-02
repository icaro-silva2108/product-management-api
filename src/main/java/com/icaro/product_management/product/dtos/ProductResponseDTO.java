package com.icaro.product_management.product.dtos;

import com.icaro.product_management.category.dtos.CategoryResponseDTO;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponseDTO(

        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        CategoryResponseDTO category,
        Instant createdAt,
        Instant updatedAt
) {}