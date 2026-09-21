package com.aicad.api.domain.model.credit.value;

import com.aicad.api.domain.exception.InvalidDomainValueException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void addsAndSubtractsSameCurrency() {
        Money left = Money.ofPositive(new BigDecimal("100.00"), "USD");
        Money right = Money.ofPositive(new BigDecimal("25.50"), "USD");

        assertThat(left.add(right).amount()).isEqualByComparingTo("125.50");
        assertThat(left.subtract(Money.ofPositive(new BigDecimal("40.00"), "USD")).amount())
                .isEqualByComparingTo("60.00");
    }

    @Test
    void comparesAmounts() {
        Money larger = Money.ofPositive(new BigDecimal("10.00"), "USD");
        Money smaller = Money.ofPositive(new BigDecimal("5.00"), "USD");

        assertThat(larger.isGreaterThan(smaller)).isTrue();
        assertThat(larger.isGreaterThanOrEqual(larger)).isTrue();
        assertThat(Money.zero("USD").isZero()).isTrue();
    }

    @Test
    void rejectsInvalidCurrency() {
        assertThatThrownBy(this::createMoneyWithInvalidCurrency)
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void rejectsNegativeNonNegativeAmount() {
        assertThatThrownBy(this::createMoneyWithNegativeNonNegativeAmount)
                .isInstanceOf(InvalidDomainValueException.class);
    }

    private void createMoneyWithInvalidCurrency() {
        Money.ofPositive(new BigDecimal("1.00"), "usd");
    }

    private void createMoneyWithNegativeNonNegativeAmount() {
        Money.ofNonNegative(new BigDecimal("-1.00"), "USD");
    }

    @Test
    void rejectsCurrencyMismatchOnAdd() {
        Money usd = Money.ofPositive(new BigDecimal("1.00"), "USD");
        Money eur = Money.ofPositive(new BigDecimal("1.00"), "EUR");

        assertThatThrownBy(() -> usd.add(eur)).isInstanceOf(InvalidDomainValueException.class);
    }
}
