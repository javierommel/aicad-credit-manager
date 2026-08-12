package com.aicad.api.domain.event;

import java.util.UUID;

public record CreditApplicationRejectedEvent(
        UUID applicationId,
        UUID customerId,
        String reason
) implements DomainEvent {
}
