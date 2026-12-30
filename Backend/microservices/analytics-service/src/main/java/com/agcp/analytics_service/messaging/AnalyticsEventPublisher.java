package com.agcp.analytics_service.messaging;
import tools.jackson.databind.json.JsonMapper;
import com.agcp.analytics_service.dto.GroupStatisticsDTO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

@Component
public class AnalyticsEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public AnalyticsEventPublisher(
            RabbitTemplate rabbitTemplate,
            JsonMapper jsonMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publierResultat(
            GroupValidatedEvent groupe,
            GroupStatisticsDTO statistiques) {

        AnalyticsComputedEvent evenement =
                new AnalyticsComputedEvent(
                        UUID.randomUUID().toString(),
                        "AnalyticsComputed",
                        Instant.now().toString(),
                        groupe.eventId(),
                        groupe.groupId(),
                        statistiques
                );

        byte[] contenu = jsonMapper.writeValueAsBytes(evenement);

        Message message = MessageBuilder
                .withBody(contenu)
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setMessageId(evenement.eventId())
                .build();

        rabbitTemplate.send(
                RabbitConfig.EXCHANGE,
                RabbitConfig.COMPUTED_KEY,
                message
        );

        System.out.println(
                "MS6 : evenement AnalyticsComputed publie pour le groupe "
                        + groupe.groupId()
        );
    }
}