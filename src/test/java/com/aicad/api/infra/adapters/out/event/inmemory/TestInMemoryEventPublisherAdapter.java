package com.aicad.api.infra.adapters.out.event.inmemory;

import com.aicad.api.application.port.out.EventPublisherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Stub de eventos para perfiles de test ({@code test}, {@code oauth-test}). No usar en runtime del TFM.
 */
@Component
@Profile({"test", "oauth-test"})
@ConditionalOnProperty(name = "credit.events.publisher", havingValue = "in-memory")
@Slf4j
public class TestInMemoryEventPublisherAdapter implements EventPublisherPort {

    @Override
    public void publish(Object domainEvent) {
        log.debug("Domain event published (test stub): {}", domainEvent);
    }
}
