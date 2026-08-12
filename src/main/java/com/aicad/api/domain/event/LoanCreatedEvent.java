package com.aicad.api.domain.event;

import com.aicad.api.domain.model.credit.value.Money;

import java.math.BigDecimal;
import java.util.UUID;

public record LoanCreatedEvent(
        UUID loanId,
        UUID applicationId,
        UUID customerId,
        Money principal,
        BigDecimal annualInterestRate,
        int termMonths
) implements DomainEvent {
}
