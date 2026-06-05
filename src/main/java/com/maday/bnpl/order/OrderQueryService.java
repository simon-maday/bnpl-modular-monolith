package com.maday.bnpl.order;

import com.maday.bnpl.order.application.OrderService;
import com.maday.bnpl.common.dto.OrderDTO;
import org.springframework.stereotype.Service;

@Service
public class OrderQueryService {

    private final OrderService orderService;

    public OrderQueryService(OrderService orderService) {
        this.orderService = orderService;
    }

    public OrderDTO getOrderById(long id) {
        var order = this.orderService.getById(id);
        return (order != null) ? new OrderDTO(order.getId(), order.getUserId(), order.getAmount()) : null;
    }
}
