package com.aicad.api.application.usecase.credit.support;

import com.aicad.api.application.port.out.EventPublisherPort;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecordingEventPublisher implements EventPublisherPort {

    private final List<Object> events = new ArrayList<>();

    @Override
    public void publish(Object domainEvent) {
        events.add(domainEvent);
    }

    public List<Object> publishedEvents() {
        return Collections.unmodifiableList(events);
    }

    public void clear() {
        events.clear();
    }
}
