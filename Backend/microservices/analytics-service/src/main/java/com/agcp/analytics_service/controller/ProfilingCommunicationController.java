
package com.agcp.analytics_service.controller;

import com.agcp.analytics_service.client.ProfilingClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class ProfilingCommunicationController {

    private final ProfilingClient profilingClient;

    public ProfilingCommunicationController(ProfilingClient profilingClient) {
        this.profilingClient = profilingClient;
    }

    @GetMapping("/profiling-hello")
    public String getProfilingHello() {
        return profilingClient.helloProfiling();
    }
}
