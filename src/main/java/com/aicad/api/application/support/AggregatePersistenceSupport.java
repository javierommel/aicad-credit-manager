package com.aicad.api.application.support;

import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.domain.model.credit.AggregateRoot;

import java.util.function.UnaryOperator;

/**
 * Orquestación repetida en casos de uso: persistir agregado y publicar eventos de dominio.
 */
public final class AggregatePersistenceSupport {

    private AggregatePersistenceSupport() {
    }

    public static <T extends AggregateRoot> T saveAndPublishEvents(
            T aggregate,
            UnaryOperator<T> save,
            EventPublisherPort eventPublisher
    ) {
        T saved = save.apply(aggregate);
        DomainEventDispatcher.publishAll(eventPublisher, saved);
        return saved;
    }
}
