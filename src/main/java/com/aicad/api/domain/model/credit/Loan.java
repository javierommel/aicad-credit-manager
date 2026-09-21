package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.event.LoanCreatedEvent;
import com.aicad.api.domain.event.LoanDisbursedEvent;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.exception.InvalidLoanStateException;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.service.AmortizationCalculator;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Loan extends AggregateRoot {

    private final UUID id;
    private final UUID applicationId;
    private final CustomerId customerId;
    private final Money principal;
    private final InterestRate annualInterestRate;
    private final int termMonths;
    private final Instant createdAt;

    private LoanStatus status;
    private AmortizationSchedule schedule;
    private Instant disbursedAt;
    private Instant updatedAt;

    private Loan(LoanSnapshot state) {
        this.id = state.id();
        this.applicationId = state.applicationId();
        this.customerId = state.customerId();
        this.principal = state.principal();
        this.annualInterestRate = state.annualInterestRate();
        this.termMonths = state.termMonths();
        this.status = state.status();
        this.schedule = state.schedule();
        this.disbursedAt = state.disbursedAt();
        this.createdAt = state.createdAt();
        this.updatedAt = state.updatedAt();
    }

    public static Loan createFromApprovedApplication(
            CreditApplication application,
            Money approvedAmount,
            InterestRate interestRate,
            LocalDate firstDueDate,
            Instant now
    ) {
        Objects.requireNonNull(application, "application must not be null");
        if (!application.isApproved()) {
            throw new InvalidDomainValueException("Loan can only be created from an approved credit application");
        }

        var installments = AmortizationCalculator.calculate(
                approvedAmount,
                interestRate,
                application.term().months(),
                firstDueDate
        );

        UUID loanId = UUID.randomUUID();
        Loan loan = rehydrate(new LoanSnapshot(
                loanId,
                application.id(),
                application.customerId(),
                approvedAmount,
                interestRate,
                application.term().months(),
                LoanStatus.PENDING_DISBURSEMENT,
                AmortizationSchedule.of(installments),
                null,
                now,
                now
        ));

        loan.registerEvent(new LoanCreatedEvent(
                loanId,
                application.id(),
                application.customerId().value(),
                approvedAmount,
                interestRate.annualRate(),
                application.term().months()
        ));

        return loan;
    }

    public static Loan rehydrate(LoanSnapshot state) {
        return new Loan(state);
    }

    public void disburse(Instant instant) {
        requireStatus(LoanStatus.PENDING_DISBURSEMENT, "disburse");
        status = LoanStatus.ACTIVE;
        disbursedAt = instant;
        updatedAt = instant;
        registerEvent(new LoanDisbursedEvent(id, customerId.value()));
    }

    public void registerPayment(Payment payment) {
        requireStatus(LoanStatus.ACTIVE, "register payment");
        Objects.requireNonNull(payment, "payment must not be null");
        if (!payment.loanId().equals(id)) {
            throw new InvalidDomainValueException("Payment does not belong to this loan");
        }

        Money outstanding = schedule.totalOutstanding();
        if (payment.amount().isGreaterThan(outstanding)) {
            throw new InvalidDomainValueException("Payment amount exceeds outstanding loan balance");
        }

        schedule = schedule.applyPayment(payment.amount());
        updatedAt = payment.appliedAt();

        if (schedule.isFullyPaid()) {
            status = LoanStatus.PAID_OFF;
        }
    }

    public boolean isFullyPaid() {
        return status == LoanStatus.PAID_OFF || schedule.isFullyPaid();
    }

    public UUID id() {
        return id;
    }

    public UUID applicationId() {
        return applicationId;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public Money principal() {
        return principal;
    }

    public InterestRate annualInterestRate() {
        return annualInterestRate;
    }

    public int termMonths() {
        return termMonths;
    }

    public LoanStatus status() {
        return status;
    }

    public AmortizationSchedule schedule() {
        return schedule;
    }

    public Optional<Instant> disbursedAt() {
        return Optional.ofNullable(disbursedAt);
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private void requireStatus(LoanStatus expected, String action) {
        if (status != expected) {
            throw new InvalidLoanStateException(status, action);
        }
    }
}
