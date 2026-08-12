package com.aicad.api.infra.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "credit.events.publisher", havingValue = "rabbit")
public class RabbitEventConfig {

    public static final String EXCHANGE_NAME = "credit.domain.events";
    public static final String QUEUE_NAME = "credit.domain.events.queue";

    @Bean
    TopicExchange creditEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    Queue creditEventsQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    Binding creditEventsBinding(Queue creditEventsQueue, TopicExchange creditEventsExchange) {
        return BindingBuilder.bind(creditEventsQueue).to(creditEventsExchange).with("#");
    }
}
