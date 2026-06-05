package com.maday.bnpl.order;

import com.maday.bnpl.order.domain.Order;
import com.maday.bnpl.order.domain.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderTest {
    @Test
    void shouldCreateOrderSuccessfully() {
        var order = Order.create(1L, new BigDecimal("100"));

        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(new BigDecimal("100"), order.getAmount());
    }

    @Test
    void shouldFailWhenAmountIsZero() {
        assertThrows(IllegalArgumentException.class, () ->
                Order.create(1L, BigDecimal.ZERO)
        );
    }

    @Test
    void shouldMarkOrderAsPaid() {
        Order order = Order.create(1L, new BigDecimal("50"));

        order.markAsPaid();

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void shouldNotAllowPayingTwice() {
        Order order = Order.create(1L, new BigDecimal("50"));

        order.markAsPaid();

        assertThrows(IllegalStateException.class, order::markAsPaid);
    }

    @Test
    void shouldMarkOrderAsFailed() {
        Order order = Order.create(1L, new BigDecimal("50"));

        order.markFailed();

        assertEquals(OrderStatus.FAILED, order.getStatus());
    }
}
