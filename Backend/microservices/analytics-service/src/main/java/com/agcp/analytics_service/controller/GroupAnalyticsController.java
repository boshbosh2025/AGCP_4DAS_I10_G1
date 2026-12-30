
package com.agcp.analytics_service.controller;

import com.agcp.analytics_service.entity.GroupAnalytics;
import com.agcp.analytics_service.service.GroupAnalyticsService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;

@Tag(
        name = "Statistiques AGCP",
        description = "Suivi et analyse des donnees des groupes"
)
@RestController
@RequestMapping("/api/analytics/groups")
public class GroupAnalyticsController {

    private final GroupAnalyticsService service;

    public GroupAnalyticsController(GroupAnalyticsService service) {
        this.service = service;
    }

    // CREATE
    @Operation(summary = "Enregistrer les statistiques d'un groupe")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Statistiques enregistrees"),
            @ApiResponse(responseCode = "400", description = "Donnees non valides")
    })
    @PostMapping
    public ResponseEntity<GroupAnalytics> create(
            @RequestBody GroupAnalytics analyse) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(analyse));
    }

    // READ ALL
    @Operation(summary = "Consulter les statistiques disponibles")
    @ApiResponse(
            responseCode = "200",
            description = "Liste des statistiques"
    )
    @GetMapping
    public List<GroupAnalytics> getAll() {
        return service.getAll();
    }

    // READ BY ID
    @Operation(summary = "Afficher une analyse par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Analyse retrouvee"),
            @ApiResponse(responseCode = "404", description = "Aucune analyse correspondante")
    })
    @GetMapping("/{id}")
    public GroupAnalytics getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // UPDATE
    @Operation(summary = "Actualiser les statistiques d'un groupe")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques actualisees"),
            @ApiResponse(responseCode = "400", description = "Valeurs non valides"),
            @ApiResponse(responseCode = "404", description = "Analyse inexistante")
    })
    @PutMapping("/{id}")
    public GroupAnalytics update(
            @PathVariable Long id,
            @RequestBody GroupAnalytics analyse) {

        return service.update(id, analyse);
    }

    // DELETE
    @Operation(summary = "Supprimer les statistiques d'un groupe")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Statistiques supprimees"),
            @ApiResponse(responseCode = "404", description = "Analyse inexistante")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
