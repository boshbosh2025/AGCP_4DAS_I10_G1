
package com.agcp.analytics_service.controller;

import com.agcp.analytics_service.dto.GroupStatisticsDTO;
import com.agcp.analytics_service.service.GroupStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Statistiques des groupes",
        description = "Indicateurs calcules a partir des groupes du MS3")
public class GroupStatisticsController {

    private final GroupStatisticsService statisticsService;

    public GroupStatisticsController(
            GroupStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @Operation(
            summary = "Consulter les statistiques des groupes",
            description = "Recupere les groupes du MS3 via OpenFeign et calcule les indicateurs"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques calculees"),
            @ApiResponse(responseCode = "503", description = "Group Service indisponible")
    })
    @GetMapping("/statistics")
    public GroupStatisticsDTO getStatistics() {
        return statisticsService.calculateStatistics();
    }
}
