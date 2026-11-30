package com.example.exam_java.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

/**
 * Format commun des réponses d'erreur JSON de l'API.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Format standardisé des erreurs retournées par l'API")
public record ApiErrorResponse(
        @Schema(description = "Code statut HTTP numérique", example = "400")
        int status,

        @Schema(description = "Message d'erreur lisible", example = "Données invalides")
        String message,

        @Schema(description = "Détail des erreurs par champ (le cas échéant)")
        Map<String, String> errors,

        @Schema(description = "Horodatage UTC de l'erreur", example = "2026-11-20T12:00:00Z")
        Instant timestamp,

        @Schema(description = "Chemin de la requête ayant provoqué l'erreur", example = "/api/products")
        String path
) {
}
