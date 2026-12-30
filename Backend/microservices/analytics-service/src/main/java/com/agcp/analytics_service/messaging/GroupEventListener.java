package com.agcp.analytics_service.messaging;

import com.agcp.analytics_service.service.GroupStatisticsService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GroupEventListener {

    private final JsonMapper jsonMapper;
    private final GroupStatisticsService statisticsService;
    private final AnalyticsEventPublisher publisher;

    // Eviter de traiter deux fois le meme evenement pendant l'execution
    private final Set<String> evenementsTraites =
            ConcurrentHashMap.newKeySet();

    public GroupEventListener(
            JsonMapper jsonMapper,
            GroupStatisticsService statisticsService,
            AnalyticsEventPublisher publisher) {

        this.jsonMapper = jsonMapper;
        this.statisticsService = statisticsService;
        this.publisher = publisher;
    }

    @RabbitListener(queues = RabbitConfig.ANALYTICS_QUEUE)
    public void recevoirGroupeValide(Message message) {

        GroupValidatedEvent evenement = jsonMapper.readValue(
                message.getBody(),
                GroupValidatedEvent.class
        );

        if (evenement.eventId() == null ||
                evenement.eventId().isBlank() ||
                evenement.groupId() == null ||
                !"GroupValidated".equals(evenement.eventType())) {

            throw new IllegalArgumentException(
                    "Evenement GroupValidated invalide"
            );
        }

        if (evenementsTraites.contains(evenement.eventId())) {
            System.out.println(
                    "MS6 : evenement deja traite : " + evenement.eventId()
            );
            return;
        }

        System.out.println(
                "MS6 : groupe valide recu : " + evenement.groupName()
        );

        // Reutiliser le calcul statistique existant
        var statistiques = statisticsService.calculateStatistics();

        // Publier le resultat dans RabbitMQ
        publisher.publierResultat(evenement, statistiques);

        evenementsTraites.add(evenement.eventId());

        System.out.println(
                "MS6 : statistiques calculees et AnalyticsComputed publie"
        );
    }
}