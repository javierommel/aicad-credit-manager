package com.aicad.api.domain.event;

import java.util.UUID;

public record LoanDisbursedEvent(
        UUID loanId,
        UUID customerId
) implements DomainEvent {
}
