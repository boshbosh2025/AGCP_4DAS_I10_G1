
package com.agcp.api_gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @GetMapping("/fallback/analytics")
    public ResponseEntity<String> analyticsFallback() {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Analytics Service MS6 est temporairement indisponible.");
    }

    @GetMapping("/fallback/group")
    public ResponseEntity<String> groupFallback() {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Group Service MS3 est temporairement indisponible.");
    }

}
