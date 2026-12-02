package com.agcp.group_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(
        name = "Course Group Service - MS3",
        description = "API de test et de supervision du microservice Course / Group AGCP"
)
public class HelloController {

    @Value("${server.port}")
    private String port;

    @Operation(summary = "Page d'accueil du microservice")
    @GetMapping("/")
    public String home() {
        return "Course Group Service MS3 is running";
    }

    @Operation(summary = "Verifier le fonctionnement du microservice")
    @GetMapping("/hello")
    public String hello() {
        return "Hello I'm service 3";
    }

    @Operation(summary = "Identifier l'instance Group qui repond")
    @GetMapping("/instance")
    public String instance() {
        return "Reponse de Course Group Service - Port : " + port;
    }
}