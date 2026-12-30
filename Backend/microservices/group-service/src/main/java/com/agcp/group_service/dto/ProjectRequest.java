package com.agcp.group_service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// Donnees envoyees pour creer ou modifier un projet
public record ProjectRequest(

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 100, message = "Le titre ne doit pas depasser 100 caracteres")
        String title,

        @Size(max = 500, message = "La description ne doit pas depasser 500 caracteres")
        String description,

        @NotBlank(message = "L'identifiant de l'enseignant est obligatoire")
        String teacherId,

        // Regle metier 1 : la deadline ne peut pas etre dans le passe
        @NotNull(message = "La deadline est obligatoire")
        @FutureOrPresent(message = "La deadline ne peut pas etre dans le passe")
        LocalDate deadline
) {
}