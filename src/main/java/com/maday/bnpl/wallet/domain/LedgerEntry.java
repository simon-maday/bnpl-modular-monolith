package com.maday.bnpl.wallet.domain;

import com.maday.bnpl.common.valueobject.Money;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Money amount;

    @Enumerated(EnumType.STRING)
    private EntryType type; // DEBIT, CREDIT

    private Reference reference;

    private LocalDateTime createdAt;

    protected  LedgerEntry() {
    }

    private LedgerEntry(Builder builder) {
        this.amount = builder.amount;
        this.type = builder.type;
        this.reference = builder.reference;
        this.createdAt = builder.createdAt;
    }

    public static LedgerEntry create(Money amount, EntryType type, Reference reference) {
        return builder()
                .amount(amount)
                .type(type)
                .reference(reference)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Money amount;
        private EntryType type;
        private Reference reference;
        private LocalDateTime createdAt;

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder type(EntryType type) {
            this.type = type;
            return this;
        }

        public Builder reference(Reference reference) {
            this.reference = reference;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public LedgerEntry build() {
            if(amount == null){
                throw new IllegalStateException("Invalid payment");
            }
            return new LedgerEntry(this);
        }
    }



}
