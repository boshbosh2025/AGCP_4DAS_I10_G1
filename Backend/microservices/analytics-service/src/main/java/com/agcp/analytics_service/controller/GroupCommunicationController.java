
package com.agcp.analytics_service.controller;

import com.agcp.analytics_service.client.GroupClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class GroupCommunicationController {

    private final GroupClient groupClient;

    public GroupCommunicationController(GroupClient groupClient) {
        this.groupClient = groupClient;
    }

    @GetMapping("/group-hello")
    public String getGroupHello() {
        return groupClient.helloGroup();
    }
}
