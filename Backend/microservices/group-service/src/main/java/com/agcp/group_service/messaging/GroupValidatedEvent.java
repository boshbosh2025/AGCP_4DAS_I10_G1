package com.agcp.group_service.messaging;

import com.agcp.group_service.model.Group;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

// Evenement "un groupe a ete valide" (fait accompli, verbe au passe)
public record GroupValidatedEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String groupId,
        String projectId,
        String groupName,
        Double qualityScore,
        List<Member> members) {

    public static final String TYPE = "GroupValidated";

    public record Member(String studentId, String role) {
    }

    public static GroupValidatedEvent of(Group group) {
        List<Member> members = group.getMembers().stream()
                .map(m -> new Member(m.getStudentId(), m.getRole()))
                .toList();
        return new GroupValidatedEvent(
                UUID.randomUUID().toString(),   // id unique : permet d'ignorer un doublon
                TYPE,
                Instant.now(),
                group.getId(),
                group.getProjectId(),
                group.getName(),
                group.getQualityScore(),
                members);
    }
}