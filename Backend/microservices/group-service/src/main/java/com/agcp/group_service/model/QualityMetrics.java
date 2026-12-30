package com.agcp.group_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// Indicateurs de qualite d'un groupe propose, recus de MS4 (asynchrone). Collection : "quality_metrics"
@Document(collection = "quality_metrics")
public class QualityMetrics {

    @Id
    private String id;
    private String eventId;          // pour l'idempotence (ne pas traiter 2 fois le meme evenement)
    private String requestId;        // la demande GroupingRequest
    private Long mlRunId;
    private String groupName;        // nom donne par MS4 ("Groupe 1")
    private List<String> members = new ArrayList<>();
    private Double diversity;
    private Double balance;
    private Double cohesion;
    private Double score;
    private Instant receivedAt;

    public QualityMetrics() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public Long getMlRunId() { return mlRunId; }
    public void setMlRunId(Long mlRunId) { this.mlRunId = mlRunId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public List<String> getMembers() { return members; }
    public void setMembers(List<String> members) { this.members = members; }

    public Double getDiversity() { return diversity; }
    public void setDiversity(Double diversity) { this.diversity = diversity; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    public Double getCohesion() { return cohesion; }
    public void setCohesion(Double cohesion) { this.cohesion = cohesion; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Instant getReceivedAt() { return receivedAt; }
    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }
}