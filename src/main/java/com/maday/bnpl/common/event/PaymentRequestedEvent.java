package com.maday.bnpl.common.event;

import com.maday.bnpl.common.valueobject.Money;

public record PaymentRequestedEvent(
        Long paymentId,
        Long userId,
        Money amount,
        String purpose,
        String referenceId
) {}