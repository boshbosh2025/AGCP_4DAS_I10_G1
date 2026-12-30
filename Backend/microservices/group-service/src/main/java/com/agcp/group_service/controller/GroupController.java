package com.agcp.group_service.controller;

import com.agcp.group_service.dto.GroupRequest;
import com.agcp.group_service.dto.GroupUpdateRequest;
import com.agcp.group_service.dto.MembersRequest;
import com.agcp.group_service.model.Group;
import com.agcp.group_service.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@Tag(name = "Groupes", description = "CRUD des groupes, gestion des membres et validation")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @Operation(summary = "Lister les groupes (tous, ou ceux d'un projet avec ?projectId=)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des groupes"),
            @ApiResponse(responseCode = "404", description = "Projet introuvable")
    })
    @GetMapping
    public List<Group> findAll(
            @Parameter(description = "Filtrer par projet (optionnel)")
            @RequestParam(required = false) String projectId) {
        return (projectId == null) ? groupService.findAll() : groupService.findByProject(projectId);
    }

    @Operation(summary = "Lire un groupe par son id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Groupe trouve"),
            @ApiResponse(responseCode = "404", description = "Groupe introuvable")
    })
    @GetMapping("/{id}")
    public Group findById(@PathVariable String id) {
        return groupService.findById(id);
    }

    @Operation(summary = "Creer un groupe dans un projet")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Groupe cree (statut PROPOSED)"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Projet introuvable"),
            @ApiResponse(responseCode = "409", description = "Nom deja pris, plus de 10 membres, doublon ou etudiant deja dans un groupe")
    })
    @PostMapping
    public ResponseEntity<Group> create(@Valid @RequestBody GroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.create(request));
    }

    @Operation(summary = "Renommer un groupe")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Groupe modifie"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Groupe introuvable"),
            @ApiResponse(responseCode = "409", description = "Groupe deja valide ou nom deja pris")
    })
    @PutMapping("/{id}")
    public Group update(@PathVariable String id, @Valid @RequestBody GroupUpdateRequest request) {
        return groupService.update(id, request);
    }

    @Operation(summary = "Ajuster les membres d'un groupe (remplace la liste)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Membres mis a jour"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Groupe introuvable"),
            @ApiResponse(responseCode = "409", description = "Groupe valide, plus de 10 membres, doublon ou etudiant deja dans un groupe")
    })
    @PutMapping("/{id}/members")
    public Group updateMembers(@PathVariable String id, @Valid @RequestBody MembersRequest request) {
        return groupService.updateMembers(id, request);
    }

    @Operation(summary = "Valider un groupe (il devient verrouille)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Groupe valide (statut VALIDATED)"),
            @ApiResponse(responseCode = "404", description = "Groupe introuvable"),
            @ApiResponse(responseCode = "409", description = "Deja valide ou moins de 2 membres")
    })
    @PutMapping("/{id}/validate")
    public Group validate(@PathVariable String id) {
        return groupService.validate(id);
    }

    @Operation(summary = "Supprimer un groupe")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Groupe supprime"),
            @ApiResponse(responseCode = "404", description = "Groupe introuvable"),
            @ApiResponse(responseCode = "409", description = "Un groupe valide ne peut pas etre supprime")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        groupService.delete(id);
        return ResponseEntity.noContent().build();
    }
}