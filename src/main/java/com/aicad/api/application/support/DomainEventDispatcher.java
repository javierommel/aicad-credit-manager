package com.aicad.api.application.support;

import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.domain.model.credit.AggregateRoot;

public final class DomainEventDispatcher {

    private DomainEventDispatcher() {
    }

    public static void publishAll(EventPublisherPort eventPublisher, AggregateRoot aggregate) {
        aggregate.pullDomainEvents().forEach(eventPublisher::publish);
    }
}
