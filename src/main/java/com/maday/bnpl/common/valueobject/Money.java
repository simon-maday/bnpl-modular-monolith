package com.maday.bnpl.common.valueobject;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.math.BigDecimal;

@Embeddable
public record Money(
        @Column(name = "amount", nullable = false, precision = 19, scale = 2)
        BigDecimal amount,

        @Enumerated(EnumType.STRING)
        @Column(name = "currency", nullable = false)
        Currency currency
) {

    public static final Currency SYSTEM_CURRENCY = Currency.USD;

    public Money {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Invalid scale");
        }
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO, SYSTEM_CURRENCY);
    }

    public static Money of(BigDecimal amount) {
        return of(amount, SYSTEM_CURRENCY);
    }

    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount,currency);
    }

    public Money add(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money negate() {
        return new Money(this.amount.negate(), this.currency);
    }

    public boolean isLessThan(Money other) {
        validateSameCurrency(other);
        return this.amount.compareTo(other.amount) < 0;
    }

    public boolean isNegativeOrZero() {
        return this.amount.compareTo(BigDecimal.ZERO) <= 0;
    }

    public Money toMoney(BigDecimal amount) {
        return Money.of(amount, this.currency);
    }

    private void validateSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
    }

    public boolean isGreaterThanOrEqual(Money other) {
        return this.amount.compareTo(other.amount) >= 0;
    }

    public boolean isGreaterThanZero() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }
}
