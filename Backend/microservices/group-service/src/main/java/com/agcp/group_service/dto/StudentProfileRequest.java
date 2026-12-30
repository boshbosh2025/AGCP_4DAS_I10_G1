package com.agcp.group_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

// Un etudiant et ses criteres (ex : {"gpa": 15, "java": 8, "communication": 6})
public record StudentProfileRequest(

        @NotBlank(message = "L'identifiant de l'etudiant est obligatoire")
        String studentId,

        @NotEmpty(message = "Les criteres (features) sont obligatoires")
        Map<String, Double> features
) {
}