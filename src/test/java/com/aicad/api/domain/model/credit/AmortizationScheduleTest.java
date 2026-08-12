package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.model.credit.value.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AmortizationScheduleTest {

    @Test
    void appliesPartialPaymentToFirstInstallment() {
        Installment first = installment(1, "100.00");
        Installment second = installment(2, "100.00");
        AmortizationSchedule schedule = AmortizationSchedule.of(List.of(first, second));

        AmortizationSchedule updated = schedule.applyPayment(Money.ofPositive(new BigDecimal("40.00"), "USD"));

        assertThat(updated.installments().getFirst().paidAmount().amount())
                .isEqualByComparingTo("40.00");
        assertThat(updated.installments().getFirst().status()).isEqualTo(InstallmentStatus.PENDING);
        assertThat(updated.installments().get(1)).isEqualTo(second);
    }

    @Test
    void appliesPaymentAcrossMultipleInstallments() {
        Installment first = installment(1, "100.00");
        Installment second = installment(2, "100.00");
        AmortizationSchedule schedule = AmortizationSchedule.of(List.of(first, second));

        AmortizationSchedule updated = schedule.applyPayment(Money.ofPositive(new BigDecimal("150.00"), "USD"));

        assertThat(updated.installments().getFirst().status()).isEqualTo(InstallmentStatus.PAID);
        assertThat(updated.installments().get(1).paidAmount().amount())
                .isEqualByComparingTo("50.00");
    }

    @Test
    void skipsAlreadyPaidInstallmentsWhenApplyingRemainingPayment() {
        Installment paid = Installment.rehydrate(
                1,
                LocalDate.of(2026, 2, 1),
                Money.ofPositive(new BigDecimal("80.00"), "USD"),
                Money.ofPositive(new BigDecimal("20.00"), "USD"),
                Money.ofPositive(new BigDecimal("100.00"), "USD"),
                InstallmentStatus.PAID,
                Money.ofPositive(new BigDecimal("100.00"), "USD")
        );
        Installment pending = installment(2, "100.00");
        AmortizationSchedule schedule = AmortizationSchedule.of(List.of(paid, pending));

        AmortizationSchedule updated = schedule.applyPayment(Money.ofPositive(new BigDecimal("100.00"), "USD"));

        assertThat(updated.installments().getFirst()).isEqualTo(paid);
        assertThat(updated.installments().get(1).status()).isEqualTo(InstallmentStatus.PAID);
    }

    private Installment installment(int number, String totalAmount) {
        return Installment.scheduled(
                number,
                LocalDate.of(2026, number, 1),
                Money.ofPositive(new BigDecimal(totalAmount), "USD"),
                Money.zero("USD"),
                Money.ofPositive(new BigDecimal(totalAmount), "USD")
        );
    }
}
