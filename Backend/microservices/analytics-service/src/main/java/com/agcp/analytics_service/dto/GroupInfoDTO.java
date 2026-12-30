
package com.agcp.analytics_service.dto;

import java.util.List;

public class GroupInfoDTO {

    private String id;
    private String projectId;
    private String name;
    private String status;
    private Double qualityScore;
    private List<MemberInfoDTO> members;

    public GroupInfoDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(Double qualityScore) {
        this.qualityScore = qualityScore;
    }

    public List<MemberInfoDTO> getMembers() {
        return members;
    }

    public void setMembers(List<MemberInfoDTO> members) {
        this.members = members;
    }
}
