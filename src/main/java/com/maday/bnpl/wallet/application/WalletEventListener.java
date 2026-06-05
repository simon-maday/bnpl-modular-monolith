package com.maday.bnpl.wallet.application;

import com.maday.bnpl.common.event.PaymentRequestedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
public class WalletEventListener {
    private final WalletService walletService;

    public WalletEventListener(WalletService walletService) {
        this.walletService = walletService;
    }

    @ApplicationModuleListener
    public void handle(PaymentRequestedEvent event) {
        walletService.handlePaymentRequest(event);
    }
}
