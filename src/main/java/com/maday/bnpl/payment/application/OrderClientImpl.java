package com.maday.bnpl.payment.application;

import com.maday.bnpl.order.OrderQueryService;
import com.maday.bnpl.common.dto.OrderDTO;
import org.springframework.stereotype.Component;

@Component
public class OrderClientImpl implements OrderClient {
    private final OrderQueryService orderService;

    public OrderClientImpl(OrderQueryService orderService) {
        this.orderService = orderService;
    }

    @Override
    public OrderDTO getOrderById(Long orderId) {
        return orderService.getOrderById(orderId);
    }
}
