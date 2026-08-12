package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.event.CreditApplicationApprovedEvent;
import com.aicad.api.domain.event.CreditApplicationRejectedEvent;
import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.aicad.api.domain.exception.InvalidCreditApplicationStateException;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class CreditApplication extends AggregateRoot {

    private final UUID id;
    private final CustomerId customerId;
    private final Money requestedAmount;
    private final Term term;
    private final String purpose;
    private final Instant createdAt;

    private CreditApplicationStatus status;
    private String rejectionReason;
    private Instant updatedAt;

    private CreditApplication(
            UUID id,
            CustomerId customerId,
            Money requestedAmount,
            Term term,
            String purpose,
            CreditApplicationStatus status,
            String rejectionReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.customerId = customerId;
        this.requestedAmount = requestedAmount;
        this.term = term;
        this.purpose = purpose;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static CreditApplication create(
            CustomerId customerId,
            Money requestedAmount,
            Term term,
            String purpose,
            Instant now
    ) {
        validatePurpose(purpose);
        UUID id = UUID.randomUUID();
        return new CreditApplication(
                id,
                customerId,
                requestedAmount,
                term,
                purpose.trim(),
                CreditApplicationStatus.DRAFT,
                null,
                now,
                now
        );
    }

    public static CreditApplication rehydrate(
            UUID id,
            CustomerId customerId,
            Money requestedAmount,
            Term term,
            String purpose,
            CreditApplicationStatus status,
            String rejectionReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new CreditApplication(
                id,
                customerId,
                requestedAmount,
                term,
                purpose,
                status,
                rejectionReason,
                createdAt,
                updatedAt
        );
    }

    public void submit(Instant now) {
        requireStatus(CreditApplicationStatus.DRAFT, "submit");
        status = CreditApplicationStatus.SUBMITTED;
        updatedAt = now;
        registerEvent(new CreditApplicationSubmittedEvent(id, customerId.value()));
    }

    public void markUnderReview(Instant now) {
        requireStatus(CreditApplicationStatus.SUBMITTED, "mark under review");
        status = CreditApplicationStatus.UNDER_REVIEW;
        updatedAt = now;
    }

    public void approve(Money approvedAmount, InterestRate interestRate, Instant now) {
        requireReviewableStatus("approve");
        Objects.requireNonNull(approvedAmount, "approvedAmount must not be null");
        Objects.requireNonNull(interestRate, "interestRate must not be null");
        if (!approvedAmount.currency().equals(requestedAmount.currency())) {
            throw new InvalidDomainValueException("Approved amount currency must match requested amount currency");
        }
        status = CreditApplicationStatus.APPROVED;
        updatedAt = now;
        registerEvent(new CreditApplicationApprovedEvent(
                id,
                customerId.value(),
                approvedAmount,
                interestRate.annualRate()
        ));
    }

    public void reject(String reason, Instant now) {
        requireReviewableStatus("reject");
        if (reason == null || reason.isBlank()) {
            throw new InvalidDomainValueException("Rejection reason is required");
        }
        status = CreditApplicationStatus.REJECTED;
        rejectionReason = reason.trim();
        updatedAt = now;
        registerEvent(new CreditApplicationRejectedEvent(id, customerId.value(), rejectionReason));
    }

    public boolean isApproved() {
        return status == CreditApplicationStatus.APPROVED;
    }

    public UUID id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public Money requestedAmount() {
        return requestedAmount;
    }

    public Term term() {
        return term;
    }

    public String purpose() {
        return purpose;
    }

    public CreditApplicationStatus status() {
        return status;
    }

    public Optional<String> rejectionReason() {
        return Optional.ofNullable(rejectionReason);
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private void requireReviewableStatus(String action) {
        if (status != CreditApplicationStatus.SUBMITTED && status != CreditApplicationStatus.UNDER_REVIEW) {
            throw new InvalidCreditApplicationStateException(status, action);
        }
    }

    private void requireStatus(CreditApplicationStatus expected, String action) {
        if (status != expected) {
            throw new InvalidCreditApplicationStateException(status, action);
        }
    }

    private static void validatePurpose(String purpose) {
        if (purpose == null || purpose.isBlank()) {
            throw new InvalidDomainValueException("Purpose must not be blank");
        }
    }
}
