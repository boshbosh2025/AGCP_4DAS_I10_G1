package com.agcp.group_service.client;

import java.util.List;
import java.util.Map;

// Copie du "contrat" JSON de MS4 (memes noms de champs que schemas.py en Python)
public final class MlClusteringDtos {

    private MlClusteringDtos() {
    }

    // ----- envoye a MS4 -----
    public record Student(String studentId, Map<String, Double> features) {
    }

    public record Request(int groupSize, String strategy, List<Student> students) {
    }

    // ----- recu de MS4 -----
    public record Quality(Double diversity, Double balance, Double cohesion, Double score) {
    }

    public record ProposedGroup(String name, List<String> members, Quality quality) {
    }

    public record Result(Long runId, String strategy, int groupSize, String algorithm,
                         Double globalScore, List<ProposedGroup> groups) {
    }
}