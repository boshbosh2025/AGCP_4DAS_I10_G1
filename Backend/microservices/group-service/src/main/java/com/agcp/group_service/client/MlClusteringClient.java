package com.agcp.group_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// Appel SYNCHRONE de MS4 par son NOM Eureka : pas d'URL en dur.
// Spring Cloud LoadBalancer demande a Eureka ou se trouve "ml-clustering-service".
@FeignClient(name = "ml-clustering-service")
public interface MlClusteringClient {

    @PostMapping("/api/ml/clusters")
    MlClusteringDtos.Result cluster(@RequestBody MlClusteringDtos.Request request);
}