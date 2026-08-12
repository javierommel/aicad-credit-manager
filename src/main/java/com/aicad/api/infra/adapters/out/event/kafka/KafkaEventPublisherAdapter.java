package com.aicad.api.infra.adapters.out.event.kafka;

import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.infra.adapters.out.event.common.DomainEventSerializer;
import com.aicad.api.infra.config.CreditEventProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "credit.events.publisher", havingValue = "kafka")
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final DomainEventSerializer domainEventSerializer;
    private final CreditEventProperties creditEventProperties;

    @Override
    public void publish(Object domainEvent) {
        try {
            String topic = creditEventProperties.getTopic();
            String key = domainEventSerializer.resolvePartitionKey(domainEvent);
            String payload = domainEventSerializer.serialize(domainEvent);

            kafkaTemplate.send(topic, key, payload).get();
            log.info("Domain event published to Kafka: type={}, topic={}, key={}",
                    domainEvent.getClass().getSimpleName(), topic, key);
        } catch (Exception ex) {
            log.error("Failed to publish domain event type={}", domainEvent.getClass().getSimpleName(), ex);
        }
    }
}
