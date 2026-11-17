package com.elpollon.backend.service;

import com.elpollon.backend.domain.order.Order;
import com.elpollon.backend.domain.order.OrderRepository;
import com.elpollon.backend.domain.orderitem.OrderItemRepository;
import com.elpollon.backend.domain.user.UserRepository;
import com.elpollon.backend.dto.admin.DashboardStatsResponse;
import com.elpollon.backend.dto.admin.SalesByDayResponse;
import com.elpollon.backend.dto.admin.TopProductResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    public AdminDashboardService(OrderRepository orderRepository,
                                 OrderItemRepository orderItemRepository,
                                 UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getSummary() {
        BigDecimal totalSales = orderRepository.getTotalRevenue();
        if (totalSales == null) totalSales = BigDecimal.ZERO;

        Long totalOrders = orderRepository.getTotalOrdersCount();
        if (totalOrders == null) totalOrders = 0L;

        BigDecimal averageTicket = totalOrders > 0
                ? totalSales.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Long totalCustomers = userRepository.countClients();
        if (totalCustomers == null) totalCustomers = 0L;

        return new DashboardStatsResponse(totalSales, totalOrders, averageTicket, totalCustomers);
    }

    @Transactional(readOnly = true)
    public List<SalesByDayResponse> getSalesByDay() {
        List<Order> allOrders = orderRepository.findAll();

        Map<java.time.LocalDate, BigDecimal> grouped = allOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getCreatedAt().toLocalDate(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotal, BigDecimal::add)
                ));

        return grouped.entrySet().stream()
                .map(e -> new SalesByDayResponse(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TopProductResponse> getTopProducts() {
        List<Object[]> results = orderItemRepository.findTopProducts(PageRequest.of(0, 5));
        return results.stream()
                .map(r -> new TopProductResponse((String) r[0], ((Number) r[1]).longValue()))
                .collect(Collectors.toList());
    }
}