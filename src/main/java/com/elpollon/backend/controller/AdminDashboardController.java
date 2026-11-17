package com.elpollon.backend.controller;

import com.elpollon.backend.dto.admin.DashboardStatsResponse;
import com.elpollon.backend.dto.admin.SalesByDayResponse;
import com.elpollon.backend.dto.admin.TopProductResponse;
import com.elpollon.backend.service.AdminDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    public AdminDashboardController(AdminDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardStatsResponse getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/sales-by-day")
    public List<SalesByDayResponse> getSalesByDay() {
        return dashboardService.getSalesByDay();
    }

    @GetMapping("/top-products")
    public List<TopProductResponse> getTopProducts() {
        return dashboardService.getTopProducts();
    }
}