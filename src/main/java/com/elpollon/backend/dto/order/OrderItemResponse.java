package com.elpollon.backend.dto.order;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {}