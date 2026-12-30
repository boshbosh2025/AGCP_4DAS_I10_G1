package com.agcp.analytics_service.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Exchange commun aux microservices AGCP
    public static final String EXCHANGE = "agcp.events";

    // Evenement envoye par MS3
    public static final String GROUP_VALIDATED_KEY = "group.validated";

    // File d'attente propre a notre MS6
    public static final String ANALYTICS_QUEUE = "analytics.group-validated";

    // Evenement publie par notre MS6
    public static final String COMPUTED_KEY = "analytics.computed";

    // Declaration de l'exchange RabbitMQ
    @Bean
    public TopicExchange agcpEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    // Declaration de notre file d'attente
    @Bean
    public Queue analyticsQueue() {
        return new Queue(ANALYTICS_QUEUE, true);
    }

    // Liaison de notre file avec les evenements du MS3
    @Bean
    public Binding analyticsBinding() {
        return BindingBuilder
                .bind(analyticsQueue())
                .to(agcpEventsExchange())
                .with(GROUP_VALIDATED_KEY);
    }
}