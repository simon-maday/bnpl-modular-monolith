package com.maday.bnpl.payment.web;

import com.maday.bnpl.payment.domain.Payment;

public record PaymentResponse(
        Long id,
        String status
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getStatus().name());
    }
}