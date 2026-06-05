package com.maday.bnpl.order.web;

import java.math.BigDecimal;

public record CreateOrderRequest(
        Long userId,
        BigDecimal amount
) {}