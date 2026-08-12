package com.aicad.api.domain.event;

import java.util.UUID;

public record CreditApplicationSubmittedEvent(
        UUID applicationId,
        UUID customerId
) implements DomainEvent {
}
