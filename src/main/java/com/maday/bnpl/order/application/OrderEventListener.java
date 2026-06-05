package com.maday.bnpl.order.application;

import com.maday.bnpl.common.event.PaymentRequestedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private final OrderService orderService;

    public OrderEventListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @ApplicationModuleListener
    public void handle(PaymentRequestedEvent event) {
        if(event.purpose().equals("ORDER"))
        try {
            orderService.markPaid(Long.parseLong(event.referenceId()));
        } catch (Exception ex) {
            orderService.markFailed(Long.parseLong(event.referenceId()));
        }
    }
}
