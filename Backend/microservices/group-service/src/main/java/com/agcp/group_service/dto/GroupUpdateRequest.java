package com.agcp.group_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Donnees envoyees pour modifier un groupe (PUT /api/groups/{id})
public record GroupUpdateRequest(

        @NotBlank(message = "Le nom du groupe est obligatoire")
        @Size(max = 50, message = "Le nom ne doit pas depasser 50 caracteres")
        String name
) {
}