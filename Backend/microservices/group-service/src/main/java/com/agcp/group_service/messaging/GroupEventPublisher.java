package com.agcp.group_service.messaging;

import com.agcp.group_service.model.Group;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// Publie vers l'EXCHANGE avec une CLE DE ROUTAGE, jamais directement dans une queue
@Component
public class GroupEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(GroupEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public GroupEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;

        this.rabbitTemplate.setConfirmCallback((correlation, ack, cause) -> {
            String id = correlation != null ? correlation.getId() : "?";
            if (ack) {
                log.debug("RabbitMQ a confirme l'evenement {}", id);
            } else {
                log.error("RabbitMQ n'a PAS confirme l'evenement {} : {}", id, cause);
            }
        });

        this.rabbitTemplate.setReturnsCallback(returned ->
                log.warn("Evenement non routable (aucune queue liee a '{}') : {}",
                        returned.getRoutingKey(), returned.getReplyText()));
    }

    // Appelee APRES l'enregistrement : on n'annonce jamais un fait qui n'a pas eu lieu
    public void publishGroupValidated(Group group) {
        GroupValidatedEvent event = GroupValidatedEvent.of(group);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    RabbitConfig.GROUP_VALIDATED_KEY,
                    event,
                    message -> {
                        message.getMessageProperties().setMessageId(event.eventId());
                        message.getMessageProperties().setType(event.eventType());
                        return message;
                    },
                    new CorrelationData(event.eventId()));
            log.info("Evenement {} publie : groupe {} (eventId={})",
                    event.eventType(), event.groupId(), event.eventId());
        } catch (AmqpException ex) {
            // RabbitMQ arrete : le groupe est quand meme valide, on journalise l'erreur
            log.error("Echec de publication de l'evenement {} pour le groupe {} : {}",
                    event.eventType(), event.groupId(), ex.getMessage());
        }
    }
}