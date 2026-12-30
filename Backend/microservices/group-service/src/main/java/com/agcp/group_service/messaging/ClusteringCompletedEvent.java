package com.agcp.group_service.messaging;

import java.util.List;

// Evenement recu de MS4 (memes noms que le JSON publie par messaging.py en Python)
public record ClusteringCompletedEvent(
        String eventId,
        String eventType,
        String occurredAt,
        String requestId,
        Long runId,
        String strategy,
        Double globalScore,
        List<GroupResult> groups) {

    public record Quality(Double diversity, Double balance, Double cohesion, Double score) {
    }

    public record GroupResult(String name, List<String> members, Quality quality) {
    }
}