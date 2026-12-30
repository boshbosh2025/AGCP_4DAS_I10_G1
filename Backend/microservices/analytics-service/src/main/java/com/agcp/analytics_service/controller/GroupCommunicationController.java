
package com.agcp.analytics_service.controller;

import com.agcp.analytics_service.client.GroupClient;
import com.agcp.analytics_service.dto.GroupInfoDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics/communication")
public class GroupCommunicationController {

    private final GroupClient groupClient;

    public GroupCommunicationController(GroupClient groupClient) {
        this.groupClient = groupClient;
    }

    @GetMapping("/groups")
    public List<GroupInfoDTO> getGroups() {
        return groupClient.getAllGroups();
    }

    @GetMapping("/groups/{id}")
    public GroupInfoDTO getGroupById(@PathVariable String id) {
        return groupClient.getGroupById(id);
    }

    @GetMapping("/projects/{projectId}/groups")
    public List<GroupInfoDTO> getGroupsByProject(
            @PathVariable String projectId) {
        return groupClient.getGroupsByProject(projectId);
    }
}
