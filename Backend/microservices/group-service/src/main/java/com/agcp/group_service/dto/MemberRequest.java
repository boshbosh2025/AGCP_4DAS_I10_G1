package com.agcp.group_service.dto;

import jakarta.validation.constraints.NotBlank;

// Un membre envoye par le client : l'etudiant et son role (LEADER ou MEMBER)
public record MemberRequest(

        @NotBlank(message = "L'identifiant de l'etudiant est obligatoire")
        String studentId,

        String role   // optionnel : MEMBER par defaut
) {
}