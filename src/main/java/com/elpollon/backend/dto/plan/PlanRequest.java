package com.elpollon.backend.dto.plan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PlanRequest(
        @NotBlank String name,
        @NotNull @Min(1) Integer durationDays,
        String description,
        Boolean active,  // nullable: en create se default a true (mismo comportamiento que el original)
        @NotNull @DecimalMin("0.00") BigDecimal price
) {}