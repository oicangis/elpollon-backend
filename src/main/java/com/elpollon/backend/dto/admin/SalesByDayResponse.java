package com.elpollon.backend.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesByDayResponse(
        LocalDate date,
        BigDecimal total
) {}