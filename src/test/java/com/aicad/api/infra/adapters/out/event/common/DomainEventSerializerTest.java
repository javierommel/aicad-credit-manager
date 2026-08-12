package com.aicad.api.infra.adapters.out.event.common;

import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventSerializerTest {

    private DomainEventSerializer serializer;

    @BeforeEach
    void setUp() {
        serializer = new DomainEventSerializer(new ObjectMapper().registerModule(new JavaTimeModule()));
    }

    @Test
    void serializesDomainEventWithEnvelope() throws Exception {
        UUID applicationId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, UUID.randomUUID());

        String json = serializer.serialize(event);

        assertThat(json).contains("CreditApplicationSubmittedEvent");
        assertThat(json).contains("eventId");
        assertThat(json).contains(applicationId.toString());
    }

    @Test
    void resolvesPartitionKeyFromApplicationId() {
        UUID applicationId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, UUID.randomUUID());

        assertThat(serializer.resolvePartitionKey(event)).isEqualTo(applicationId.toString());
    }
}
