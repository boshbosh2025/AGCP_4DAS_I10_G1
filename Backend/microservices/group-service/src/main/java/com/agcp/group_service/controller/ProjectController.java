package com.agcp.group_service.controller;

import com.agcp.group_service.dto.ProjectRequest;
import com.agcp.group_service.model.Project;
import com.agcp.group_service.service.ProjectService;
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
@RequestMapping("/api/projects")
@Tag(name = "Projets", description = "CRUD des projets crees par les enseignants")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(summary = "Lister tous les projets")
    @ApiResponse(responseCode = "200", description = "Liste des projets")
    @GetMapping
    public List<Project> findAll() {
        return projectService.findAll();
    }

    @Operation(summary = "Lire un projet par son id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projet trouve"),
            @ApiResponse(responseCode = "404", description = "Projet introuvable")
    })
    @GetMapping("/{id}")
    public Project findById(@PathVariable String id) {
        return projectService.findById(id);
    }

    @Operation(summary = "Creer un projet (enseignant)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Projet cree"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides (titre vide, deadline passee...)")
    })
    @PostMapping
    public ResponseEntity<Project> create(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request));
    }

    @Operation(summary = "Modifier un projet")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Projet modifie"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Projet introuvable")
    })
    @PutMapping("/{id}")
    public Project update(@PathVariable String id, @Valid @RequestBody ProjectRequest request) {
        return projectService.update(id, request);
    }

    @Operation(summary = "Supprimer un projet")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Projet supprime"),
            @ApiResponse(responseCode = "404", description = "Projet introuvable"),
            @ApiResponse(responseCode = "409", description = "Le projet contient encore des groupes")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}