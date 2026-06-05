package com.maday.bnpl.wallet.domain;

import com.maday.bnpl.common.valueobject.Currency;
import com.maday.bnpl.common.valueobject.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    private WalletStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currency currency;

    @Column(name = "balance_amount", nullable = false)
    private BigDecimal balanceAmount;

    @Column(name = "credit_limit_amount", nullable = false)
    private BigDecimal creditLimitAmount;

    @Column(name = "used_credit_amount", nullable = false)
    private BigDecimal usedCreditAmount;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id") // Creates a foreign key column in journal_entries table
    private List<LedgerEntry> ledgerEntries = new ArrayList<>();

    private LocalDateTime createdAt;

    // Optimistic Lock
//    @Version
//    private Long version;

    protected Wallet() {}

    private Wallet(Builder builder) {
        this.userId = builder.userId;
        this.currency = builder.currency;
        this.balanceAmount = builder.balance.amount();
        this.creditLimitAmount = builder.creditLimit.amount();
        this.usedCreditAmount = builder.usedCredit.amount();
        this.createdAt = builder.createdAt;
        this.status = builder.status;
    }

    public static Wallet create(Long userId, Currency currency) {
        return builder()
                .userId(userId)
                .currency(currency)
                .balance(Money.zero())
                .usedCredit(Money.zero())
                .creditLimit(Money.of(BigDecimal.valueOf(1000)))
                .status(WalletStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public void deposit(BigDecimal amount, String paymentId) {
        deposit(toMoney(amount), paymentId);
    }

    public void deposit(Money amount, String paymentId) {
        validateAmount(amount);

        // First repay debt
        if (this.getUsedCredit().isGreaterThanZero()) {
            if(amount.isGreaterThanOrEqual(getUsedCredit())) {
                var remaining = amount.subtract(getUsedCredit());
                this.setUsedCredit(Money.zero());
                this.setBalance(getBalance().add(remaining));
            } else {
                setUsedCredit(getUsedCredit().subtract(amount));
            }
        } else {
            this.setBalance(getBalance().add(amount));
        }

        this.ledgerEntries.add(LedgerEntry.create(amount, EntryType.CREDIT, new Reference(paymentId, ReferenceType.PAYMENT)));
    }

    public void withdraw(BigDecimal amount, String paymentId) {
        withdraw(toMoney(amount), paymentId);
    }

    public void withdraw(Money amount, String referenceId) {
        if (!this.status.equals(WalletStatus.ACTIVE)) {
            throw new IllegalStateException("Wallet is not active");
        }

        validateAmount(amount);
        assertSameCurrency(amount);

        if(getBalance().isLessThan(amount)) {
            throw new IllegalStateException("Insufficient balance");
        }

        Money available = getBalance().add(getCreditLimit().subtract(getUsedCredit()));

        if (available.isLessThan(amount)) {
            throw new IllegalStateException("Credit limit exceeded");
        }

        // Case 1: enough balance → normal debit
        if (getBalance().isGreaterThanOrEqual(amount)) {
            setBalance(getBalance().subtract(amount));
        }
        // Case 2: partial or full credit usage
        else {
            Money remaining = amount.subtract(getBalance());

            setBalance(Money.zero());
            setUsedCredit(getUsedCredit().add(remaining));
        }

        this.ledgerEntries.add(LedgerEntry.create(amount.negate(), EntryType.DEBIT, new Reference(referenceId, ReferenceType.ORDER)));
    }

    private void validateAmount(Money amount) {
        if(amount == null || amount.isNegativeOrZero()) {
            throw new IllegalArgumentException("Invalid amount");
        }
    }

    private void assertSameCurrency(Money money) {
        if (!this.currency.equals(money.currency())) {
            throw new IllegalArgumentException("Currency mismatch");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public WalletStatus getStatus() {
        return status;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Money getBalance() {
        return new Money(balanceAmount, currency);
    }

    private void setBalance(Money money) {
        assertSameCurrency(money);
        this.balanceAmount = money.amount();
    }

    public Money getCreditLimit() {
        return new Money(creditLimitAmount, currency);
    }

    public Money getUsedCredit() {
        return new Money(usedCreditAmount, currency);
    }

    private void setUsedCredit(Money money) {
        assertSameCurrency(money);
        this.usedCreditAmount = money.amount();
    }


    public List<LedgerEntry> getLedgerEntries() {
        return ledgerEntries;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Money toMoney(BigDecimal amount) {
        return Money.of(amount, this.currency);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
       private Long userId;
       private Currency currency;
       private Money balance;
       private Money usedCredit;
       private Money creditLimit;
       private LocalDateTime createdAt;
       private WalletStatus status;

       public Builder userId(Long userId) {
           Objects.requireNonNull(userId, "userId is required");
           this.userId = userId;
           return this;
       }

       public Builder currency(Currency currency) {
           Objects.requireNonNull(currency, "currency is required");
           this.currency = currency;
           return this;
       }

       public Builder balance(Money balance) {
           Objects.requireNonNull(balance, "balance is required");
           this.balance = balance;
           return this;
       }

       public Builder usedCredit(Money usedCredit) {
           Objects.requireNonNull(usedCredit, "usedCredit is required");
           this.usedCredit = usedCredit;
           return this;
       }

       public Builder creditLimit(Money creditLimit) {
           Objects.requireNonNull(creditLimit, "creditLimit is required");
           this.creditLimit = creditLimit;
           return this;
       }

       public Builder status(WalletStatus status) {
           this.status = status;
           return this;
       }

       public Builder createdAt(LocalDateTime createdAt) {
           this.createdAt = createdAt;
           return this;
       }

       public Wallet build() {
           if(this.userId == null) {
               throw new IllegalArgumentException("userId is required");
           }
           return new Wallet(this);
       }
    }
}
