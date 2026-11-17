package com.elpollon.backend.dto.subscription;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionResponse(
        Long id,
        Long planId,
        String planName,
        String planDescription,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal price,
        boolean active  // computado: endDate >= hoy
) {}