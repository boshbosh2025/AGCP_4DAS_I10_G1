package com.agcp.group_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// La nouvelle liste complete des membres (PUT /api/groups/{id}/members)
public record MembersRequest(

        @NotNull(message = "La liste des membres est obligatoire")
        @Valid
        List<MemberRequest> members
) {
}