package com.agcp.group_service.controller;

import com.agcp.group_service.client.ProfilingClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/communication")
@Tag(name = "Communication synchrone", description = "Appel OpenFeign direct vers le microservice Profiling (MS2)")
public class CommunicationController {

    private final ProfilingClient profilingClient;

    // Spring injecte automatiquement le client Feign
    public CommunicationController(ProfilingClient profilingClient) {
        this.profilingClient = profilingClient;
    }

    @Operation(summary = "Appeler /hello du microservice Profiling (MS2) avec OpenFeign")
    @GetMapping("/profiling")
    public String callProfiling() {
        // Appel synchrone : on attend la reponse de Profiling
        return "Group Service (MS3) a recu : " + profilingClient.hello();
    }
}