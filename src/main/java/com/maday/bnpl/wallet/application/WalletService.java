package com.maday.bnpl.wallet.application;

import com.maday.bnpl.common.event.PaymentRequestedEvent;
import com.maday.bnpl.common.valueobject.Currency;
import com.maday.bnpl.wallet.domain.Wallet;
import com.maday.bnpl.wallet.infrastructure.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public void deposit(Long userId, String paymentId, BigDecimal amount) {
        var wallet = this.walletRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        wallet.deposit(amount, paymentId);
    }

    @Transactional
    public void withdraw(Long userId, String referenceId, BigDecimal amount) {
        var wallet = this.walletRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        wallet.withdraw(wallet.toMoney(amount), referenceId);
    }

    @Transactional
    public void createWallet(Long userId, Currency currency) {
        if (walletRepository.findById(userId).isPresent()) {
            throw new IllegalStateException("Wallet already exists");
        }
        this.walletRepository.save(Wallet.create(userId, currency));
    }

    @Transactional
    public void handlePaymentRequest(PaymentRequestedEvent event) {
        var wallet = walletRepository.findByIdForUpdate(event.userId())
                .orElseThrow();

        switch (event.purpose()) {

            case "TOP_UP" ->
                    wallet.deposit(event.amount(), event.paymentId().toString());

            case "ORDER_PAYMENT" ->
                    wallet.withdraw(event.amount(), event.referenceId());

            case "REFUND" ->
                    wallet.deposit(event.amount(), event.referenceId());
        }
    }
}
