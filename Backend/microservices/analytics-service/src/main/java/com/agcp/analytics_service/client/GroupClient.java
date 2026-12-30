
package com.agcp.analytics_service.client;

import com.agcp.analytics_service.dto.GroupInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "group-service")
public interface GroupClient {

    @GetMapping("/api/groups")
    List<GroupInfoDTO> getAllGroups();

    @GetMapping("/api/groups/{id}")
    GroupInfoDTO getGroupById(@PathVariable("id") String id);

    @GetMapping("/api/groups")
    List<GroupInfoDTO> getGroupsByProject(
            @RequestParam("projectId") String projectId);
}
