package com.agcp.group_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "agcp.events";

    // ----- MS3 PRODUCTEUR : GroupValidated -----
    public static final String GROUP_VALIDATED_KEY = "group.validated";

    // ----- MS3 CONSOMMATEUR : ClusteringCompleted (publie par MS4) -----
    public static final String CLUSTERING_COMPLETED_KEY = "clustering.completed";
    public static final String CLUSTERING_COMPLETED_QUEUE = "group-service.clustering-completed";
    public static final String DEAD_LETTER_EXCHANGE = "agcp.events.dlx";
    public static final String CLUSTERING_COMPLETED_DLQ = "group-service.clustering-completed.dlq";

    @Bean
    public TopicExchange agcpEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false); // durable, pas d'auto-suppression
    }

    // Exchange de rebut : recoit les messages rejetes
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    // DLQ : la "poubelle" des messages illisibles
    @Bean
    public Queue clusteringCompletedDlq() {
        return QueueBuilder.durable(CLUSTERING_COMPLETED_DLQ).build();
    }

    @Bean
    public Binding clusteringCompletedDlqBinding() {
        return BindingBuilder.bind(clusteringCompletedDlq()).to(deadLetterExchange()).with(CLUSTERING_COMPLETED_QUEUE);
    }

    // La queue de MS3 : un message rejete part vers la DLQ
    @Bean
    public Queue clusteringCompletedQueue() {
        return QueueBuilder.durable(CLUSTERING_COMPLETED_QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", CLUSTERING_COMPLETED_QUEUE)
                .build();
    }

    // Binding : agcp.events --(clustering.completed)--> queue de MS3
    @Bean
    public Binding clusteringCompletedBinding() {
        return BindingBuilder.bind(clusteringCompletedQueue()).to(agcpEventsExchange()).with(CLUSTERING_COMPLETED_KEY);
    }

    // Messages en JSON (envoi ET reception)
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}