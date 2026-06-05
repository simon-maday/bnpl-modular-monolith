package com.maday.bnpl.payment;

import com.maday.bnpl.common.dto.OrderDTO;
import com.maday.bnpl.common.event.PaymentRequestedEvent;
import com.maday.bnpl.common.valueobject.Currency;
import com.maday.bnpl.order.OrderQueryService;
import com.maday.bnpl.payment.application.PaymentService;
import com.maday.bnpl.payment.domain.PaymentPurpose;
import com.maday.bnpl.payment.web.PaymentRequest;
import com.maday.bnpl.wallet.domain.Wallet;
import com.maday.bnpl.wallet.infrastructure.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.BDDMockito.given;

@Testcontainers
@ApplicationModuleTest
class PaymentModuleTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");


    @Container
    static GenericContainer<?> redis =
            new GenericContainer<>("redis:7-alpine")
                    .withExposedPorts(6379);

    static {
        postgres.start();
        redis.start();
    }

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    PaymentService paymentService;

    @MockitoBean
    WalletRepository walletRepository;

    @MockitoBean
    OrderQueryService orderQueryService;

    @Test
    void shouldPublishPaymentRequestedEvent(Scenario scenario) {

        given(orderQueryService.getOrderById(1L))
                .willReturn(new OrderDTO(1L, 10L, new BigDecimal("100.00")));

        var request = new PaymentRequest(1L, BigDecimal.valueOf(100), PaymentPurpose.ORDER, "1");

        scenario
                .stimulate(() -> paymentService.requestPayment( "IDEMPOTENCY_KEY", request))
                .andWaitForEventOfType(PaymentRequestedEvent.class)
                .toArriveAndVerify(event -> {
                    assertThat(event.referenceId()).isEqualTo("1");
                });
    }

    @Test
    void shouldUpdateWalletAfterPayment(Scenario scenario) {
        given(orderQueryService.getOrderById(1L))
                .willReturn(new OrderDTO(1L, 10L, new BigDecimal("100.00")));

        given(walletRepository.findByUserId(1L))
                .willReturn(Optional.of(Wallet.create(1L, Currency.USD)));

        var request = new PaymentRequest(1L, new BigDecimal("100.00"), PaymentPurpose.ORDER, "1");

        scenario
                .stimulate(() -> paymentService.requestPayment( "IDEMPOTENCY_KEY1", request))
                .andWaitForStateChange(() -> walletRepository.findByUserId(1L))
                .andVerify(wallet -> assertThat(wallet.get().getBalance().amount())
                        .isEqualByComparingTo("0"));

    }
}