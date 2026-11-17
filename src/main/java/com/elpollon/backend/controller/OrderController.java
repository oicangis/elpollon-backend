package com.elpollon.backend.controller;

import com.elpollon.backend.dto.order.OrderResponse;
import com.elpollon.backend.security.UserPrincipal;
import com.elpollon.backend.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal UserPrincipal user) {
        return orderService.getOrdersForUser(user.getId());
    }
}