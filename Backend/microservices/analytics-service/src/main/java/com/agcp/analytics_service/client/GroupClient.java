
package com.agcp.analytics_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "GROUP-SERVICE")
public interface GroupClient {

    @GetMapping("/hello")
    String helloGroup();
}
