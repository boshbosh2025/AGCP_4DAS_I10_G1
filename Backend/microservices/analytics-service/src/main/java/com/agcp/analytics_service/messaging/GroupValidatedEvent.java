package com.agcp.analytics_service.messaging;

import java.util.List;

public record GroupValidatedEvent(
        String eventId,
        String eventType,
        String occurredAt,
        String groupId,
        String projectId,
        String groupName,
        Double qualityScore,
        List<Member> members
) {
    public record Member(
            String studentId,
            String role
    ) {}
}