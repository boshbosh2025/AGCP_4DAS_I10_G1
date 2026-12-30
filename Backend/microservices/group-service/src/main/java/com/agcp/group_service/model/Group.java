package com.agcp.group_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// Un groupe d'etudiants dans un projet. Collection MongoDB : "groups"
@Document(collection = "groups")
public class Group {

    @Id
    private String id;
    private String projectId;               // le projet auquel il appartient
    private String requestId;               // demande de constitution (GroupingRequest), null si cree a la main
    private String name;
    private GroupStatus status;
    private Double qualityScore;            // rempli plus tard par le ML (MS4)
    private List<GroupMember> members = new ArrayList<>();
    private Instant createdAt;

    public Group() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public GroupStatus getStatus() { return status; }
    public void setStatus(GroupStatus status) { this.status = status; }

    public Double getQualityScore() { return qualityScore; }
    public void setQualityScore(Double qualityScore) { this.qualityScore = qualityScore; }

    public List<GroupMember> getMembers() { return members; }
    public void setMembers(List<GroupMember> members) { this.members = members; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}