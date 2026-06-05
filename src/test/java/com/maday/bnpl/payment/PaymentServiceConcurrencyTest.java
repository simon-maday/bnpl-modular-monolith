package com.maday.bnpl.payment;

import com.maday.bnpl.common.dto.OrderDTO;
import com.maday.bnpl.common.exception.DuplicateRequestException;
import com.maday.bnpl.order.OrderQueryService;
import com.maday.bnpl.payment.application.PaymentService;
import com.maday.bnpl.payment.domain.PaymentPurpose;
import com.maday.bnpl.payment.web.PaymentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class PaymentServiceConcurrencyTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    static GenericContainer<?> redis =
            new GenericContainer<>("redis:7-alpine")
                    .withExposedPorts(6379);

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private PaymentService paymentService;

    @MockitoBean
    OrderQueryService orderQueryService;

    @Test
    void shouldAllowOnlyOneRequestForSameIdempotencyKey() throws InterruptedException {

        given(orderQueryService.getOrderById(1L))
                .willReturn(new OrderDTO(1L, 10L, new BigDecimal("100.00")));

        var idempotencyKey = UUID.randomUUID().toString();

        int threads = 2;
        var executor = Executors.newFixedThreadPool(threads);
        var latch = new CountDownLatch(threads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        var request = new PaymentRequest(1L, new BigDecimal("100.00"), PaymentPurpose.ORDER, "1");

        Runnable task = () -> {
            try {
                paymentService.requestPayment(
                        idempotencyKey,
                        request
                );
                successCount.incrementAndGet();
            } catch (DuplicateRequestException e) {
                failureCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        };

        for (int i = 0; i < threads; i++) {
            executor.submit(task);
        }

        latch.await();
        executor.shutdown();

        assertEquals(1, successCount.get(), "Only one request should succeed");
        assertEquals(1, failureCount.get(), "Second request should be rejected");

    }
}
