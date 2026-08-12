package com.aicad.api.infra.adapters.out.event.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Serializa eventos de dominio a JSON con sobre {@link DomainEventEnvelope}.
 * Compartido por adaptadores Kafka y RabbitMQ (DRY).
 */
@Component
public class DomainEventSerializer {

    private final ObjectMapper objectMapper;

    public DomainEventSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String serialize(Object domainEvent) throws JsonProcessingException {
        DomainEventEnvelope envelope = new DomainEventEnvelope(
                UUID.randomUUID().toString(),
                Instant.now(),
                domainEvent.getClass().getSimpleName(),
                domainEvent
        );
        return objectMapper.writeValueAsString(envelope);
    }

    /**
     * Resuelve clave de partición/routing a partir de accessors conocidos en eventos de dominio.
     */
    public String resolvePartitionKey(Object domainEvent) {
        for (String methodName : new String[]{"applicationId", "loanId", "customerId", "paymentId"}) {
            try {
                var method = domainEvent.getClass().getMethod(methodName);
                Object value = method.invoke(domainEvent);
                if (value != null) {
                    return value.toString();
                }
            } catch (ReflectiveOperationException ignored) {
                // probar siguiente accessor
            }
        }
        return UUID.randomUUID().toString();
    }
}
