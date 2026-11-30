package com.example.exam_java.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Requête d'inscription publique d'un compte USER.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Données d'inscription d'un nouvel utilisateur")
public class RegisterRequest {

    @Schema(description = "Nom complet (2 à 100 caractères après suppression des espaces périphériques)", example = "Awa Diop")
    private String name;

    @Schema(description = "Adresse email unique (254 caractères max)", example = "awa.diop@exemple.local")
    private String email;

    @Schema(description = "Mot de passe (8 à 72 caractères Unicode)", example = "MotDePasse!2026")
    private String password;

    @JsonIgnore
    @Schema(hidden = true)
    private boolean roleProvided;

    @JsonSetter("role")
    @Schema(hidden = true)
    public void setRole(Object ignored) {
        this.roleProvided = true;
    }
}
