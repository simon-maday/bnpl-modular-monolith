package com.maday.bnpl.order;

import com.maday.bnpl.order.application.OrderService;
import com.maday.bnpl.order.domain.Order;
import com.maday.bnpl.order.domain.OrderStatus;
import com.maday.bnpl.order.infrastructure.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
@Transactional
public class OrderServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldMarkOrderAsPaid() {
        var order = orderRepository.save(Order.create(1L, new BigDecimal("100")));

        orderService.markPaid(order.getId());

        Order updated = orderRepository.findById(order.getId()).orElseThrow();

        assertEquals(OrderStatus.PAID, updated.getStatus());
    }

    @Test
    void shouldMarkOrderAsFailed() {
        Order order = orderRepository.save(Order.create(1L, new BigDecimal("100")));

        orderService.markFailed(order.getId());

        Order updated = orderRepository.findById(order.getId()).orElseThrow();

        assertEquals(OrderStatus.FAILED, updated.getStatus());
    }
}
