package com.aicad.api.application.port.out;

public interface EventPublisherPort {

    void publish(Object domainEvent);
}
