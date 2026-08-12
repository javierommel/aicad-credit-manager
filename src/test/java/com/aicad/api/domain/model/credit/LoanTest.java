package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.event.LoanCreatedEvent;
import com.aicad.api.domain.event.LoanDisbursedEvent;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.exception.InvalidLoanStateException;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void createsLoanFromApprovedApplication() {
        CreditApplication application = approvedApplication();
        Money approvedAmount = Money.ofPositive(new BigDecimal("10000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.12"));

        Loan loan = Loan.createFromApprovedApplication(
                application,
                approvedAmount,
                rate,
                LocalDate.of(2026, 8, 1),
                NOW
        );

        assertThat(loan.status()).isEqualTo(LoanStatus.PENDING_DISBURSEMENT);
        assertThat(loan.schedule().installments()).hasSize(12);
        assertThat(loan.pullDomainEvents())
                .singleElement()
                .isInstanceOf(LoanCreatedEvent.class);
    }

    @Test
    void cannotCreateLoanFromNonApprovedApplication() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                Term.of(12),
                "Home improvement",
                NOW
        );

        Money approvedAmount = Money.ofPositive(new BigDecimal("10000.00"), "USD");
        InterestRate rate = InterestRate.of(new BigDecimal("0.12"));
        LocalDate firstDueDate = LocalDate.of(2026, 8, 1);

        assertThatThrownBy(() -> Loan.createFromApprovedApplication(
                application, approvedAmount, rate, firstDueDate, NOW))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void disbursesPendingLoan() {
        Loan loan = createPendingLoan();

        loan.disburse(NOW);

        assertThat(loan.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loan.disbursedAt()).contains(NOW);
        assertThat(loan.pullDomainEvents())
                .singleElement()
                .isInstanceOf(LoanDisbursedEvent.class);
    }

    @Test
    void registersPaymentAndMarksLoanPaidOff() {
        Loan loan = createActiveLoan();
        Money outstanding = loan.schedule().totalOutstanding();
        Payment payment = Payment.register(
                loan.id(),
                outstanding,
                "PAY-001",
                CLOCK
        );

        loan.registerPayment(payment);

        assertThat(loan.status()).isEqualTo(LoanStatus.PAID_OFF);
        assertThat(loan.isFullyPaid()).isTrue();
        assertThat(loan.schedule().installments())
                .allMatch(installment -> installment.status() == InstallmentStatus.PAID);
    }

    @Test
    void cannotDisburseActiveLoan() {
        Loan loan = createActiveLoan();

        assertThatThrownBy(() -> loan.disburse(NOW))
                .isInstanceOf(InvalidLoanStateException.class);
    }

    @Test
    void rejectsPaymentExceedingOutstandingBalance() {
        Loan loan = createActiveLoan();
        Payment payment = Payment.register(
                loan.id(),
                Money.ofPositive(new BigDecimal("20000.00"), "USD"),
                "PAY-002",
                CLOCK
        );

        assertThatThrownBy(() -> loan.registerPayment(payment))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    private CreditApplication approvedApplication() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                Term.of(12),
                "Capital de trabajo",
                NOW
        );
        application.submit(NOW);
        application.approve(
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.12")),
                NOW
        );
        application.pullDomainEvents();
        return application;
    }

    private Loan createPendingLoan() {
        Loan loan = Loan.createFromApprovedApplication(
                approvedApplication(),
                Money.ofPositive(new BigDecimal("10000.00"), "USD"),
                InterestRate.of(new BigDecimal("0.12")),
                LocalDate.of(2026, 8, 1),
                NOW
        );
        loan.pullDomainEvents();
        return loan;
    }

    private Loan createActiveLoan() {
        Loan loan = createPendingLoan();
        loan.disburse(NOW);
        loan.pullDomainEvents();
        return loan;
    }
}
