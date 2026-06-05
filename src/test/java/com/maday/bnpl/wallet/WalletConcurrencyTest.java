package com.maday.bnpl.wallet;

import com.maday.bnpl.common.valueobject.Currency;
import com.maday.bnpl.wallet.application.WalletService;
import com.maday.bnpl.wallet.infrastructure.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class WalletConcurrencyTest {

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
    void should_handle_concurrent_withdraw_correctly() throws InterruptedException {
        long userId = 1L;
        long paymentId = 1L;
        Currency currency = Currency.USD;

        walletService.createWallet(userId, currency);
        walletService.deposit(userId, paymentId+"", BigDecimal.valueOf(1000));

        int threadCount = 50;
        int withdrawAmount = 10;

        var executorService = Executors.newFixedThreadPool(threadCount);
        var latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            String referenceId = i + "";
            executorService.submit(() -> {
                try {
                    walletService.withdraw(userId, referenceId,  BigDecimal.valueOf(withdrawAmount));
                } catch (Exception e) {
                    IO.println(e.getMessage());
                    // some may fail if balance exhausted
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();

        var wallet = walletRepository.findById(userId).orElseThrow();

        IO.println("Final balance: " + wallet.getBalance());

        // Expected: 1000 - (50 * 10) = 500
        assertThat(wallet.getBalance().amount()).isEqualByComparingTo(BigDecimal.valueOf(500));
    }
}
