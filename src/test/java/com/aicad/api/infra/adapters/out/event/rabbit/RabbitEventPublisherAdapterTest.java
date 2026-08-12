package com.aicad.api.infra.adapters.out.event.rabbit;

import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.aicad.api.infra.adapters.out.event.common.DomainEventSerializer;
import com.aicad.api.infra.config.CreditEventProperties;
import com.aicad.api.infra.config.RabbitEventConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RabbitEventPublisherAdapterTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private RabbitEventPublisherAdapter adapter;

    @BeforeEach
    void setUp() {
        CreditEventProperties properties = new CreditEventProperties();
        properties.setTopic("credit.domain.events");
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        adapter = new RabbitEventPublisherAdapter(
                rabbitTemplate,
                new DomainEventSerializer(objectMapper),
                properties
        );
    }

    @Test
    void publishesSerializedEventToConfiguredExchange() {
        UUID applicationId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, customerId);

        adapter.publish(event);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitEventConfig.EXCHANGE_NAME),
                eq("credit.domain.events"),
                payloadCaptor.capture()
        );
        assertThat(payloadCaptor.getValue()).contains("CreditApplicationSubmittedEvent");
    }

    @Test
    void logsWhenBrokerPublishFails() {
        var event = new CreditApplicationSubmittedEvent(UUID.randomUUID(), UUID.randomUUID());
        doThrow(new AmqpException("broker unavailable"))
                .when(rabbitTemplate)
                .convertAndSend(eq(RabbitEventConfig.EXCHANGE_NAME), eq("credit.domain.events"), anyString());

        assertThatCode(() -> adapter.publish(event)).doesNotThrowAnyException();
    }
}
