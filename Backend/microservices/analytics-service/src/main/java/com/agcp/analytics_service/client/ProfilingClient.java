
package com.agcp.analytics_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
        name = "serviceprofiling",
        url = "${profiling.service.url}"
)
public interface ProfilingClient {

    @GetMapping("/hello")
    String helloProfiling();
}
