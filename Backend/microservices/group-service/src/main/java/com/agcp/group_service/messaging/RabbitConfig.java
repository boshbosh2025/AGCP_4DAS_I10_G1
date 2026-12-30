package com.agcp.group_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Le producteur (MS3) declare l'exchange. Chaque consommateur declare SA queue.
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "agcp.events";
    public static final String GROUP_VALIDATED_KEY = "group.validated";

    @Bean
    public TopicExchange agcpEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false); // durable, pas d'auto-suppression
    }

    // Messages en JSON : lisibles par tous les microservices
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}