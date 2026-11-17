package com.elpollon.backend.dto.admin;

import java.math.BigDecimal;

public record DashboardStatsResponse(
        BigDecimal totalSales,
        Long totalOrders,
        BigDecimal averageTicket,
        Long totalCustomers
) {}