package com.elpollon.backend.dto.plan;

import java.math.BigDecimal;

public record PlanResponse(
        Long id,
        String name,
        Integer durationDays,
        String description,
        Boolean active,
        BigDecimal price
) {}