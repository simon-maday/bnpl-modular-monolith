package com.maday.bnpl.order.web;

import com.maday.bnpl.order.domain.Order;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        Long userId,
        BigDecimal amount,
        String status
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getAmount(),
                order.getStatus().name()
        );
    }
}