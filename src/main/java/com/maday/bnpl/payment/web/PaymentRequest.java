package com.maday.bnpl.payment.web;

import com.maday.bnpl.payment.domain.PaymentPurpose;

import java.math.BigDecimal;

public record PaymentRequest(
        Long userId,
        BigDecimal amount,
        PaymentPurpose purpose,
        String referenceId
) {}