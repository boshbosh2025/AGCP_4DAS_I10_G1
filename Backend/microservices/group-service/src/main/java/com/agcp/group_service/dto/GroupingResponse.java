package com.agcp.group_service.dto;

import com.agcp.group_service.model.Group;
import com.agcp.group_service.model.GroupingRequest;

import java.util.List;

// Reponse : la demande + les groupes proposes crees a partir du resultat de MS4
public record GroupingResponse(GroupingRequest request, List<Group> groups) {
}