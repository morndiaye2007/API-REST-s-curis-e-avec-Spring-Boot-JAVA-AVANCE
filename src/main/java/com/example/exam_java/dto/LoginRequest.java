package com.example.exam_java.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Requête d'authentification par email et mot de passe.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Identifiants de connexion")
public class LoginRequest {

    @Schema(description = "Adresse email du compte", example = "awa.diop@exemple.local")
    private String email;

    @Schema(description = "Mot de passe du compte", example = "MotDePasse!2026")
    private String password;
}
