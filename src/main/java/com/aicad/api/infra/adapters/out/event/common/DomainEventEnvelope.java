package com.aicad.api.infra.adapters.out.event.common;

import java.time.Instant;

public record DomainEventEnvelope(
        String eventId,
        Instant occurredAt,
        String eventType,
        Object payload
) {
}
