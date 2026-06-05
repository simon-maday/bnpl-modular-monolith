package com.maday.bnpl.wallet;

import com.maday.bnpl.common.valueobject.Currency;
import com.maday.bnpl.wallet.application.WalletService;
import com.maday.bnpl.wallet.infrastructure.WalletRepository;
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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Transactional
public class WalletServiceIntegrationTest {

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
    private WalletService walletService;

    @Autowired
    private WalletRepository walletRepository;

    @Test
    void should_deposit_money() {
        Long userId = 1L;
        Long paymentId = 1L;

        walletService.createWallet(userId, Currency.USD);
        walletService.deposit(userId, paymentId + "", BigDecimal.valueOf(100));

        var wallet = walletRepository.findByIdForUpdate(userId).orElseThrow();

        assertThat(wallet.getBalance().amount())
                .isEqualByComparingTo("100");
    }

    @Test
    void should_withdraw_money() {
        Long userId = 2L;
        Long paymentId = 1L;
        Long orderId = 1L;

        walletService.createWallet(userId, Currency.USD);
        walletService.deposit(userId, paymentId + "", BigDecimal.valueOf(200));

        walletService.withdraw(userId, orderId + "", BigDecimal.valueOf(50));

        var wallet = walletRepository.findByIdForUpdate(userId).orElseThrow();

        assertThat(wallet.getBalance().amount())
                .isEqualByComparingTo("150");
    }

    @Test
    void should_fail_when_insufficient_balance() {
        Long userId = 3L;
        Long orderId = 1L;
        walletService.createWallet(userId,  Currency.USD);

        assertThatThrownBy(() ->
                walletService.withdraw(userId, orderId + "", BigDecimal.valueOf(10))
        ).isInstanceOf(IllegalStateException.class);
    }
}
