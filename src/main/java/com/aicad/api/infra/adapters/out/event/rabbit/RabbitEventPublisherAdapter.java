package com.aicad.api.infra.adapters.out.event.rabbit;

import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.infra.adapters.out.event.common.DomainEventSerializer;
import com.aicad.api.infra.config.CreditEventProperties;
import com.aicad.api.infra.config.RabbitEventConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "credit.events.publisher", havingValue = "rabbit")
@RequiredArgsConstructor
@Slf4j
public class RabbitEventPublisherAdapter implements EventPublisherPort {

    private final RabbitTemplate rabbitTemplate;
    private final DomainEventSerializer domainEventSerializer;
    private final CreditEventProperties creditEventProperties;

    @Override
    public void publish(Object domainEvent) {
        try {
            String routingKey = creditEventProperties.getTopic();
            String payload = domainEventSerializer.serialize(domainEvent);

            rabbitTemplate.convertAndSend(RabbitEventConfig.EXCHANGE_NAME, routingKey, payload);
            log.info("Domain event published to RabbitMQ: type={}, exchange={}, routingKey={}",
                    domainEvent.getClass().getSimpleName(), RabbitEventConfig.EXCHANGE_NAME, routingKey);
        } catch (JsonProcessingException | RuntimeException ex) {
            log.error("Failed to publish domain event type={}", domainEvent.getClass().getSimpleName(), ex);
        }
    }
}
