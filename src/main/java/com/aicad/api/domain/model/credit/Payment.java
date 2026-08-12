package com.aicad.api.domain.model.credit;

import com.aicad.api.domain.event.PaymentRegisteredEvent;
import com.aicad.api.domain.exception.InvalidDomainValueException;
import com.aicad.api.domain.model.credit.value.Money;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Payment extends AggregateRoot {

    private final UUID id;
    private final UUID loanId;
    private final Money amount;
    private final String reference;
    private final Instant appliedAt;
    private final List<PaymentAllocation> allocations;

    private Payment(
            UUID id,
            UUID loanId,
            Money amount,
            String reference,
            Instant appliedAt,
            List<PaymentAllocation> allocations
    ) {
        this.id = id;
        this.loanId = loanId;
        this.amount = amount;
        this.reference = reference;
        this.appliedAt = appliedAt;
        this.allocations = new ArrayList<>(allocations);
    }

    public static Payment register(UUID loanId, Money amount, String reference, Clock clock) {
        Objects.requireNonNull(loanId, "loanId must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(clock, "clock must not be null");
        if (reference == null || reference.isBlank()) {
            throw new InvalidDomainValueException("Payment reference must not be blank");
        }

        UUID paymentId = UUID.randomUUID();
        Payment payment = new Payment(
                paymentId,
                loanId,
                amount,
                reference.trim(),
                clock.instant(),
                List.of()
        );
        payment.registerEvent(new PaymentRegisteredEvent(paymentId, loanId, amount, reference.trim()));
        return payment;
    }

    public static Payment rehydrate(
            UUID id,
            UUID loanId,
            Money amount,
            String reference,
            Instant appliedAt,
            List<PaymentAllocation> allocations
    ) {
        return new Payment(id, loanId, amount, reference, appliedAt, allocations);
    }

    public void allocateTo(Installment installment, Money portion) {
        Objects.requireNonNull(installment, "installment must not be null");
        Objects.requireNonNull(portion, "portion must not be null");
        if (!portion.currency().equals(amount.currency())) {
            throw new InvalidDomainValueException("Allocation currency must match payment currency");
        }
        allocations.add(new PaymentAllocation(installment.number(), portion));
    }

    public UUID id() {
        return id;
    }

    public UUID loanId() {
        return loanId;
    }

    public Money amount() {
        return amount;
    }

    public String reference() {
        return reference;
    }

    public Instant appliedAt() {
        return appliedAt;
    }

    public List<PaymentAllocation> allocations() {
        return Collections.unmodifiableList(allocations);
    }
}
