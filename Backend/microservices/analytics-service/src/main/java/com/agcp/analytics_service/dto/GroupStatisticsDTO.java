
package com.agcp.analytics_service.dto;

public class GroupStatisticsDTO {

    private int totalGroups;
    private int totalMembers;
    private int validatedGroups;
    private Double averageQualityScore;

    public GroupStatisticsDTO(
            int totalGroups,
            int totalMembers,
            int validatedGroups,
            Double averageQualityScore) {

        this.totalGroups = totalGroups;
        this.totalMembers = totalMembers;
        this.validatedGroups = validatedGroups;
        this.averageQualityScore = averageQualityScore;
    }

    public int getTotalGroups() {
        return totalGroups;
    }

    public int getTotalMembers() {
        return totalMembers;
    }

    public int getValidatedGroups() {
        return validatedGroups;
    }

    public Double getAverageQualityScore() {
        return averageQualityScore;
    }
}
