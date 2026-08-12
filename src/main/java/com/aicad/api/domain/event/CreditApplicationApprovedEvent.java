package com.aicad.api.domain.event;

import com.aicad.api.domain.model.credit.value.Money;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditApplicationApprovedEvent(
        UUID applicationId,
        UUID customerId,
        Money approvedAmount,
        BigDecimal annualInterestRate
) implements DomainEvent {
}
