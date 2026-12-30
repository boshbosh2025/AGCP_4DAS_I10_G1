package com.agcp.group_service.client;

import java.util.List;
import java.util.Map;

// Objets echanges avec MS4 (memes noms que les schemas Pydantic de schemas.py)
public final class MlClusteringDtos {

    private MlClusteringDtos() {
    }

    // Envoye a MS4
    public record Student(String studentId, Map<String, Double> features) {
    }

    public record Request(int groupSize, String strategy, List<Student> students, String requestId) {
    }

    // Recu de MS4
    public record Quality(Double diversity, Double balance, Double cohesion, Double score) {
    }

    public record ProposedGroup(String name, List<String> members, Quality quality) {
    }

    public record Result(Long runId, String strategy, int groupSize, String algorithm,
                         Double globalScore, List<ProposedGroup> groups) {
    }
}