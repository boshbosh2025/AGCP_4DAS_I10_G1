package com.agcp.group_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

// Donnees envoyees pour creer un groupe (les membres sont optionnels a la creation)
public record GroupRequest(

        @NotBlank(message = "Le projet est obligatoire")
        String projectId,

        @NotBlank(message = "Le nom du groupe est obligatoire")
        @Size(max = 50, message = "Le nom ne doit pas depasser 50 caracteres")
        String name,

        @Valid
        List<MemberRequest> members
) {
}