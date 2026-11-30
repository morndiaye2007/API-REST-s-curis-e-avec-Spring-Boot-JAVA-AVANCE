package com.example.exam_java.dto;

import com.example.exam_java.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Représentation publique d'un utilisateur (sans mot de passe ni hachage).
 */
@Schema(description = "Informations d'un utilisateur")
public record UserResponse(
        @Schema(description = "Identifiant unique de l'utilisateur", example = "1")
        Long id,

        @Schema(description = "Nom de l'utilisateur", example = "Awa Diop")
        String name,

        @Schema(description = "Adresse email normalisée", example = "awa.diop@exemple.local")
        String email,

        @Schema(description = "Rôle actuel de l'utilisateur", example = "USER")
        Role role
) {
}
