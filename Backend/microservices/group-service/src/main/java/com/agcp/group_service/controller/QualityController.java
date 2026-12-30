package com.agcp.group_service.controller;

import com.agcp.group_service.model.QualityMetrics;
import com.agcp.group_service.service.QualityMetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/groups")
@Tag(name = "Indicateurs de qualite", description = "Indicateurs recus de MS4 via RabbitMQ (ClusteringCompleted)")
public class QualityController {

    private final QualityMetricsService qualityMetricsService;

    public QualityController(QualityMetricsService qualityMetricsService) {
        this.qualityMetricsService = qualityMetricsService;
    }

    @Operation(summary = "Indicateurs de qualite d'un groupe propose par le ML")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Diversite, equilibre, cohesion, score"),
            @ApiResponse(responseCode = "404", description = "Groupe introuvable, cree manuellement, ou indicateurs pas encore recus")
    })
    @GetMapping("/{id}/quality")
    public QualityMetrics quality(@PathVariable String id) {
        return qualityMetricsService.findForGroup(id);
    }
}