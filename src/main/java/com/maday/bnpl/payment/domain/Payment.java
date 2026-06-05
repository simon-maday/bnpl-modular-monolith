package com.maday.bnpl.payment.domain;

import com.maday.bnpl.common.valueobject.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payments_idempotency_key",
                        columnNames = "idempotencyKey"
                )
        }
)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private Money amount;

    @Column(name = "reference_id", nullable = false, length = 100)
    private String referenceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentPurpose purpose;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(length = 100, nullable = false)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Payment() {
    }

    private Payment(Builder builder) {
        this.userId = builder.userId;
        this.amount = builder.amount;
        this.referenceId = builder.referenceId;
        this.purpose = builder.purpose;
        this.status = builder.status;
        this.idempotencyKey = builder.idempotencyKey;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    // Factory
    public static Payment create(Long userId, BigDecimal amount, PaymentPurpose purpose, String referenceId, String idempotencyKey) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        return builder()
                .userId(userId)
                .amount(Money.of(amount))
                .status(PaymentStatus.PENDING)
                .idempotencyKey(idempotencyKey)
                .referenceId(referenceId)
                .purpose(purpose)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // Behavior
    public void markSuccess() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Invalid state transition");
        }
        this.status = PaymentStatus.SUCCESS;
        this.updatedAt = LocalDateTime.now();
    }

    public void markFailed() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Invalid state transition");
        }
        this.status = PaymentStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Money getAmount() {
        return amount;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public PaymentPurpose getPurpose() {
        return purpose;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private Money amount;
        private PaymentPurpose purpose;
        private String referenceId;
        private PaymentStatus status;
        private String idempotencyKey;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder purpose(PaymentPurpose purpose) {
            this.purpose = purpose;
            return this;
        }

        public Builder referenceId(String referenceId) {
            this.referenceId = referenceId;
            return this;
        }

        public Builder status(PaymentStatus status) {
            this.status = status;
            return this;
        }

        public Builder idempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Payment build() {
            if (referenceId == null || userId == null || amount == null || idempotencyKey == null) {
                throw new IllegalStateException("Invalid payment");
            }
            return new Payment(this);
        }
    }
}
