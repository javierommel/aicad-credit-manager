package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.event.PaymentRegisteredEvent;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.model.credit.value.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-06T15:00:00Z"), ZoneOffset.UTC);

    @Test
    void registersPaymentAndEmitsEvent() {
        UUID loanId = UUID.randomUUID();

        Payment payment = Payment.register(loanId, Money.ofPositive(new BigDecimal("100.00"), "USD"), "PAY-001", CLOCK);

        assertThat(payment.loanId()).isEqualTo(loanId);
        assertThat(payment.reference()).isEqualTo("PAY-001");
        assertThat(payment.pullDomainEvents())
                .singleElement()
                .isInstanceOf(PaymentRegisteredEvent.class);
    }

    @Test
    void rejectsBlankReference() {
        assertThatThrownBy(this::registerPaymentWithBlankReference)
                .isInstanceOf(InvalidDomainValueException.class);
    }

    private void registerPaymentWithBlankReference() {
        Payment.register(
                UUID.randomUUID(),
                Money.ofPositive(new BigDecimal("100.00"), "USD"),
                "  ",
                CLOCK
        );
    }

    @Test
    void allocatesPortionToInstallment() {
        Payment payment = Payment.register(
                UUID.randomUUID(),
                Money.ofPositive(new BigDecimal("100.00"), "USD"),
                "PAY-002",
                CLOCK
        );
        Installment installment = Installment.scheduled(
                1,
                java.time.LocalDate.of(2026, 2, 1),
                Money.ofPositive(new BigDecimal("80.00"), "USD"),
                Money.ofPositive(new BigDecimal("20.00"), "USD"),
                Money.ofPositive(new BigDecimal("100.00"), "USD")
        );

        payment.allocateTo(installment, Money.ofPositive(new BigDecimal("50.00"), "USD"));

        assertThat(payment.allocations()).hasSize(1);
        assertThat(payment.allocations().getFirst().installmentNumber()).isEqualTo(1);
    }
}
