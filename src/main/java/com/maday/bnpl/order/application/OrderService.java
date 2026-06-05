package com.maday.bnpl.order.application;

import com.maday.bnpl.order.domain.Order;
import com.maday.bnpl.order.infrastructure.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order getById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    @Transactional
    public void markPaid(long orderId) {
        var order = getById(orderId);
        order.markAsPaid();
    }

    @Transactional
    public void markFailed(long orderId) {
        var order = getById(orderId);
        order.markFailed();
    }

    public Order create(Long userId, BigDecimal amount) {
        return Order.builder().amount(amount).userId(userId).build();
    }
}
