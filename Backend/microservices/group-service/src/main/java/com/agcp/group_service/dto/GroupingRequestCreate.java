package com.agcp.group_service.dto;

import com.agcp.group_service.model.Strategy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Donnees envoyees par l'enseignant : POST /api/grouping-requests
public record GroupingRequestCreate(

        @NotBlank(message = "Le projet est obligatoire")
        String projectId,

        @Min(value = 2, message = "La taille d'un groupe doit etre au moins 2")
        @Max(value = 10, message = "La taille d'un groupe ne doit pas depasser 10")
        int groupSize,

        @NotNull(message = "La strategie est obligatoire (HETEROGENE ou HOMOGENE)")
        Strategy strategy,

        @NotNull(message = "La liste des etudiants est obligatoire")
        @Size(min = 2, message = "Il faut au moins 2 etudiants")
        @Valid
        List<StudentProfileRequest> students
) {
}