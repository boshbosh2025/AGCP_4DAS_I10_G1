package com.agcp.group_service.controller;

import com.agcp.group_service.dto.GroupingRequestCreate;
import com.agcp.group_service.dto.GroupingResponse;
import com.agcp.group_service.model.GroupingRequest;
import com.agcp.group_service.service.GroupingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grouping-requests")
@Tag(name = "Constitution des groupes (ML)", description = "MS3 appelle MS4 ML Clustering par OpenFeign via Eureka")
public class GroupingRequestController {

    private final GroupingService groupingService;

    public GroupingRequestController(GroupingService groupingService) {
        this.groupingService = groupingService;
    }

    @Operation(summary = "Lancer la constitution automatique des groupes (appel synchrone a MS4)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Groupes proposes crees"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Projet introuvable"),
            @ApiResponse(responseCode = "409", description = "Etudiant en double ou deja dans un groupe du projet"),
            @ApiResponse(responseCode = "503", description = "MS4 ML Clustering indisponible")
    })
    @PostMapping
    public ResponseEntity<GroupingResponse> create(@Valid @RequestBody GroupingRequestCreate request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupingService.create(request));
    }

    @Operation(summary = "Statut d'une demande")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Demande trouvee"),
            @ApiResponse(responseCode = "404", description = "Demande introuvable")
    })
    @GetMapping("/{id}")
    public GroupingRequest findById(@PathVariable String id) {
        return groupingService.findById(id);
    }

    @Operation(summary = "Lister les demandes (option : ?projectId=)")
    @GetMapping
    public List<GroupingRequest> findAll(@RequestParam(required = false) String projectId) {
        return groupingService.findAll(projectId);
    }
}