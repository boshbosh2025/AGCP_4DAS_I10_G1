package com.agcp.group_service.service;

import com.agcp.group_service.exception.ResourceNotFoundException;
import com.agcp.group_service.messaging.ClusteringCompletedEvent;
import com.agcp.group_service.model.Group;
import com.agcp.group_service.model.GroupMember;
import com.agcp.group_service.model.QualityMetrics;
import com.agcp.group_service.repository.QualityMetricsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class QualityMetricsService {

    private static final Logger log = LoggerFactory.getLogger(QualityMetricsService.class);

    private final QualityMetricsRepository repository;
    private final GroupService groupService;

    public QualityMetricsService(QualityMetricsRepository repository, GroupService groupService) {
        this.repository = repository;
        this.groupService = groupService;
    }

    // Appelee par le consommateur RabbitMQ quand MS4 annonce "ClusteringCompleted"
    public void handleClusteringCompleted(ClusteringCompletedEvent event) {
        // Message illisible -> exception -> rejete -> DLQ
        if (event.eventId() == null || event.groups() == null) {
            throw new IllegalArgumentException("Evenement ClusteringCompleted invalide (eventId ou groups manquant)");
        }
        // Idempotence : RabbitMQ garantit "au moins une fois", un doublon est ignore
        if (repository.existsByEventId(event.eventId())) {
            log.info("Evenement {} deja traite : ignore (consommateur idempotent)", event.eventId());
            return;
        }
        for (ClusteringCompletedEvent.GroupResult group : event.groups()) {
            QualityMetrics metrics = new QualityMetrics();
            metrics.setEventId(event.eventId());
            metrics.setRequestId(event.requestId());
            metrics.setMlRunId(event.runId());
            metrics.setGroupName(group.name());
            metrics.setMembers(new ArrayList<>(group.members()));
            metrics.setDiversity(group.quality().diversity());
            metrics.setBalance(group.quality().balance());
            metrics.setCohesion(group.quality().cohesion());
            metrics.setScore(group.quality().score());
            metrics.setReceivedAt(Instant.now());
            repository.save(metrics);
        }
        log.info("Proposition prete : indicateurs de qualite recus pour la demande {} ({} groupes)",
                event.requestId(), event.groups().size());
    }

    // GET /api/groups/{id}/quality
    public QualityMetrics findForGroup(String groupId) {
        Group group = groupService.findById(groupId);   // 404 si le groupe n'existe pas
        if (group.getRequestId() == null) {
            throw new ResourceNotFoundException("Le groupe " + groupId + " a ete cree manuellement : pas d'indicateurs ML");
        }
        Set<String> members = group.getMembers().stream().map(GroupMember::getStudentId).collect(Collectors.toSet());
        return repository.findByRequestId(group.getRequestId()).stream()
                .filter(m -> new HashSet<>(m.getMembers()).equals(members))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Indicateurs non disponibles pour le groupe " + groupId
                        + " (pas encore recus, ou membres modifies depuis la proposition)"));
    }
}