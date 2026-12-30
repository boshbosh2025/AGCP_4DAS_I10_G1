package com.agcp.group_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

// Appel DIRECT du microservice Profiling (sans passer par Eureka)
// L'adresse est lue dans application.properties (profiling.service.url)
@FeignClient(name = "serviceprofiling", url = "${profiling.service.url}")
public interface ProfilingClient {

    // Chemin exact du controleur de serviceprofiling
    @GetMapping("/hello")
    String hello();
}