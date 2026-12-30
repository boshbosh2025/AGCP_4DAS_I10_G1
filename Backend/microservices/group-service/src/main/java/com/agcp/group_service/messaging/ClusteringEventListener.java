package com.agcp.group_service.messaging;

import com.agcp.group_service.service.QualityMetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// CONSOMMATEUR RabbitMQ : recoit ClusteringCompleted publie par MS4
@Component
public class ClusteringEventListener {

    private static final Logger log = LoggerFactory.getLogger(ClusteringEventListener.class);
    private final QualityMetricsService qualityMetricsService;

    public ClusteringEventListener(QualityMetricsService qualityMetricsService) {
        this.qualityMetricsService = qualityMetricsService;
    }

    // Ack automatique si la methode reussit ; exception -> rejete sans remise en queue -> DLQ
    @RabbitListener(queues = RabbitConfig.CLUSTERING_COMPLETED_QUEUE)
    public void onClusteringCompleted(ClusteringCompletedEvent event) {
        log.info("Evenement ClusteringCompleted recu (run {}, demande {}, eventId={})",
                event.runId(), event.requestId(), event.eventId());
        qualityMetricsService.handleClusteringCompleted(event);
    }
}