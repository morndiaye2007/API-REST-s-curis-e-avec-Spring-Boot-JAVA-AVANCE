package com.example.exam_java.dto;

import com.example.exam_java.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Requête de création d'utilisateur par un administrateur.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Données de création d'un utilisateur par un administrateur")
public class UserCreateRequest {

    @Schema(description = "Nom complet (2 à 100 caractères après trim)", example = "Moussa Ndiaye")
    private String name;

    @Schema(description = "Adresse email unique (254 caractères max)", example = "moussa.ndiaye@exemple.local")
    private String email;

    @Schema(description = "Mot de passe (8 à 72 caractères Unicode)", example = "MotDePasse!2026")
    private String password;

    @Schema(description = "Rôle attribué à l'utilisateur", example = "USER")
    private Role role;
}
