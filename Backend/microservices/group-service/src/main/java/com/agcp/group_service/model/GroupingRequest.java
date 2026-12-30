package com.agcp.group_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// Une demande de constitution automatique de groupes. Collection MongoDB : "grouping_requests"
@Document(collection = "grouping_requests")
public class GroupingRequest {

    @Id
    private String id;
    private String projectId;
    private int groupSize;
    private Strategy strategy;
    private RequestStatus status;
    private Long mlRunId;                         // id de l'execution dans MS4
    private Double globalScore;                   // score global calcule par MS4
    private List<String> groupIds = new ArrayList<>();
    private String errorMessage;
    private Instant createdAt;

    public GroupingRequest() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public int getGroupSize() { return groupSize; }
    public void setGroupSize(int groupSize) { this.groupSize = groupSize; }

    public Strategy getStrategy() { return strategy; }
    public void setStrategy(Strategy strategy) { this.strategy = strategy; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public Long getMlRunId() { return mlRunId; }
    public void setMlRunId(Long mlRunId) { this.mlRunId = mlRunId; }

    public Double getGlobalScore() { return globalScore; }
    public void setGlobalScore(Double globalScore) { this.globalScore = globalScore; }

    public List<String> getGroupIds() { return groupIds; }
    public void setGroupIds(List<String> groupIds) { this.groupIds = groupIds; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}