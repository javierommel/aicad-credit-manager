package com.aicad.api.infra.adapters.out.event.rabbit;

import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.domain.event.CreditApplicationSubmittedEvent;
import com.aicad.api.infra.config.RabbitEventConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "credit.events.publisher=rabbit",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration"
})
class RabbitEventPublisherAdapterIT {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-management-alpine"));

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
    }

    @Autowired
    private EventPublisherPort eventPublisher;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    void publishesDomainEventToRabbitQueue() {
        UUID applicationId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        var event = new CreditApplicationSubmittedEvent(applicationId, customerId);

        eventPublisher.publish(event);

        Object received = rabbitTemplate.receiveAndConvert(RabbitEventConfig.QUEUE_NAME, 5000);
        assertThat(received).isNotNull();
        assertThat(received.toString()).contains("CreditApplicationSubmittedEvent");
    }
}
