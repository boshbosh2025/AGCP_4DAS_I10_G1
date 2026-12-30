package com.agcp.analytics_service.messaging;

import com.agcp.analytics_service.dto.GroupStatisticsDTO;

public record AnalyticsComputedEvent(
        String eventId,
        String eventType,
        String occurredAt,
        String sourceEventId,
        String groupId,
        GroupStatisticsDTO statistics
) {
}