package com.example.exam_java.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Réponse retournée après une authentification réussie.
 */
@Schema(description = "Jeton d'accès JWT émis après authentification")
public record AuthResponse(
        @Schema(description = "Jeton JWT signé en HS256", example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        @Schema(description = "Type de jeton", example = "Bearer")
        String tokenType,

        @Schema(description = "Durée de validité en secondes", example = "900")
        long expiresIn
) {
}
