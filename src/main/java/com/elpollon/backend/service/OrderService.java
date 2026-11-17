package com.elpollon.backend.service;

import com.elpollon.backend.domain.order.Order;
import com.elpollon.backend.domain.order.OrderRepository;
import com.elpollon.backend.domain.orderitem.OrderItem;
import com.elpollon.backend.domain.orderitem.OrderItemRepository;
import com.elpollon.backend.dto.order.OrderItemResponse;
import com.elpollon.backend.dto.order.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForUser(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (orders.isEmpty()) {
            return List.of();
        }

        // Una sola query para todos los ítems, agrupados por orderId.
        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        Map<Long, List<OrderItem>> itemsByOrder = orderItemRepository
                .findByOrderIds(orderIds)
                .stream()
                .collect(Collectors.groupingBy(oi -> oi.getOrder().getId()));

        return orders.stream()
                .map(o -> toResponse(o, itemsByOrder.getOrDefault(o.getId(), List.of())))
                .toList();
    }

    private OrderResponse toResponse(Order order, List<OrderItem> items) {
        List<OrderItemResponse> itemResponses = new ArrayList<>(items.size());
        for (OrderItem oi : items) {
            BigDecimal subtotal = oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity()));
            itemResponses.add(new OrderItemResponse(
                    oi.getProductName(),
                    oi.getUnitPrice(),
                    oi.getQuantity(),
                    subtotal
            ));
        }
        return new OrderResponse(order.getId(), order.getCreatedAt(), order.getTotal(), itemResponses);
    }
}