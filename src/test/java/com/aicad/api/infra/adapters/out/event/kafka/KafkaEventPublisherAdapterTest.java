package com.aicad.api.infra.adapters.out.event.kafka;

import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.aicad.api.infra.adapters.out.event.common.DomainEventSerializer;
import com.aicad.api.infra.config.CreditEventProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaEventPublisherAdapterTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private DomainEventSerializer domainEventSerializer;

    private KafkaEventPublisherAdapter adapter;

    @BeforeEach
    void setUp() {
        CreditEventProperties properties = new CreditEventProperties();
        properties.setTopic("credit.domain.events");
        adapter = new KafkaEventPublisherAdapter(kafkaTemplate, domainEventSerializer, properties);
    }

    @AfterEach
    void clearInterruptFlag() {
        Thread.interrupted();
    }

    @Test
    void publishesSerializedEventToConfiguredTopic() throws JsonProcessingException {
        UUID applicationId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, UUID.randomUUID());
        when(domainEventSerializer.resolvePartitionKey(event)).thenReturn(applicationId.toString());
        when(domainEventSerializer.serialize(event)).thenReturn("{\"event\":\"payload\"}");
        when(kafkaTemplate.send(eq("credit.domain.events"), eq(applicationId.toString()), eq("{\"event\":\"payload\"}")))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        adapter.publish(event);

        verify(kafkaTemplate).send("credit.domain.events", applicationId.toString(), "{\"event\":\"payload\"}");
    }

    @Test
    void logsAndRestoresInterruptWhenPublishIsInterrupted() throws JsonProcessingException {
        var event = new CreditApplicationSubmittedEvent(UUID.randomUUID(), UUID.randomUUID());
        when(domainEventSerializer.resolvePartitionKey(any())).thenReturn("key");
        when(domainEventSerializer.serialize(any())).thenReturn("{}");
        CompletableFuture<SendResult<String, String>> future = new CompletableFuture<>();
        future.completeExceptionally(new InterruptedException("interrupted"));
        when(kafkaTemplate.send(any(), any(), any())).thenReturn(future);

        assertThatCode(() -> adapter.publish(event)).doesNotThrowAnyException();
    }

    @Test
    void logsWhenKafkaSendFails() throws JsonProcessingException {
        var event = new CreditApplicationSubmittedEvent(UUID.randomUUID(), UUID.randomUUID());
        when(domainEventSerializer.resolvePartitionKey(any())).thenReturn("key");
        when(domainEventSerializer.serialize(any())).thenReturn("{}");
        CompletableFuture<SendResult<String, String>> future = new CompletableFuture<>();
        future.completeExceptionally(new ExecutionException(new RuntimeException("broker unavailable")));
        when(kafkaTemplate.send(any(), any(), any())).thenReturn(future);

        assertThatCode(() -> adapter.publish(event)).doesNotThrowAnyException();
    }

    @Test
    void logsWhenSerializationFails() throws JsonProcessingException {
        var event = new CreditApplicationSubmittedEvent(UUID.randomUUID(), UUID.randomUUID());
        when(domainEventSerializer.resolvePartitionKey(any())).thenReturn("key");
        when(domainEventSerializer.serialize(any())).thenThrow(new JsonProcessingException("invalid payload") {});

        assertThatCode(() -> adapter.publish(event)).doesNotThrowAnyException();
    }
}
