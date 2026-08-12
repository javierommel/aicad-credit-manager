package com.aicad.api.domain.model.credit.value;

import com.aicad.api.domain.exception.InvalidDomainValueException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final BigDecimal amount;
    private final String currency;

    private Money(BigDecimal amount, String currency) {
        this.amount = amount.setScale(SCALE, ROUNDING);
        this.currency = currency;
    }

    public static Money ofPositive(BigDecimal amount, String currency) {
        Objects.requireNonNull(amount, "amount must not be null");
        validateCurrency(currency);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidDomainValueException("Money amount must be greater than zero");
        }
        return new Money(amount, currency);
    }

    public static Money zero(String currency) {
        validateCurrency(currency);
        return new Money(BigDecimal.ZERO.setScale(SCALE, ROUNDING), currency);
    }

    public static Money ofNonNegative(BigDecimal amount, String currency) {
        Objects.requireNonNull(amount, "amount must not be null");
        validateCurrency(currency);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidDomainValueException("Money amount must not be negative");
        }
        return new Money(amount, currency);
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), currency);
    }

    public boolean isGreaterThan(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    public boolean isGreaterThanOrEqual(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) >= 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public BigDecimal amount() {
        return amount;
    }

    public String currency() {
        return currency;
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new InvalidDomainValueException("Currency mismatch: " + currency + " vs " + other.currency);
        }
    }

    private static void validateCurrency(String currency) {
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new InvalidDomainValueException("Currency must be a 3-letter ISO 4217 code");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money money)) {
            return false;
        }
        return amount.compareTo(money.amount) == 0 && currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}
