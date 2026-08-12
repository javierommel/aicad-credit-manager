package com.aicad.api.domain.service;

import com.aicad.api.domain.model.credit.Installment;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AmortizationCalculatorTest {

    @Test
    void calculatesFrenchAmortizationWithInterest() {
        Money principal = Money.ofPositive(new BigDecimal("10000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.12"));
        LocalDate firstDueDate = LocalDate.of(2026, 2, 1);

        List<Installment> installments = AmortizationCalculator.calculate(
                principal, rate, 12, firstDueDate);

        assertThat(installments).hasSize(12);

        BigDecimal totalPrincipal = installments.stream()
                .map(i -> i.principal().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(totalPrincipal).isEqualByComparingTo(new BigDecimal("10000.00"));

        BigDecimal firstPayment = installments.getFirst().total().amount();
        installments.subList(0, 11).forEach(installment ->
                assertThat(installment.total().amount()).isEqualByComparingTo(firstPayment));

        assertThat(installments.getFirst().dueDate()).isEqualTo(firstDueDate);
        assertThat(installments.getLast().dueDate()).isEqualTo(firstDueDate.plusMonths(11));
    }

    @Test
    void calculatesZeroInterestAmortization() {
        Money principal = Money.ofPositive(new BigDecimal("1200.00"), "USD");
        InterestRate rate = InterestRate.of(BigDecimal.ZERO);
        LocalDate firstDueDate = LocalDate.of(2026, 3, 1);

        List<Installment> installments = AmortizationCalculator.calculate(
                principal, rate, 12, firstDueDate);

        assertThat(installments).hasSize(12);
        installments.forEach(installment -> {
            assertThat(installment.interest().isZero()).isTrue();
            assertThat(installment.principal().amount()).isEqualByComparingTo("100.00");
            assertThat(installment.total().amount()).isEqualByComparingTo("100.00");
        });
    }

    @Test
    void calculatesSingleInstallmentLoan() {
        Money principal = Money.ofPositive(new BigDecimal("5000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.18"));
        LocalDate firstDueDate = LocalDate.of(2026, 4, 15);

        List<Installment> installments = AmortizationCalculator.calculate(
                principal, rate, 1, firstDueDate);

        assertThat(installments).hasSize(1);
        Installment installment = installments.getFirst();
        assertThat(installment.principal().amount()).isEqualByComparingTo("5000.00");
        assertThat(installment.interest().amount()).isEqualByComparingTo("75.00");
        assertThat(installment.total().amount()).isEqualByComparingTo("5075.00");
    }
}
