package com.aicad.api.domain.event;

import com.aicad.api.domain.model.credit.value.Money;

import java.util.UUID;

public record PaymentRegisteredEvent(
        UUID paymentId,
        UUID loanId,
        Money amount,
        String reference
) implements DomainEvent {
}
