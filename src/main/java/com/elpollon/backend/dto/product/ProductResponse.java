package com.elpollon.backend.dto.product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String type,
        Integer quantity,
        BigDecimal price,
        String imageUrl
) {}