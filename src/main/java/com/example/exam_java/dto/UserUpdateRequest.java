package com.example.exam_java.dto;

import com.example.exam_java.entity.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Requête de modification d'un utilisateur par un administrateur.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Données de modification d'un utilisateur par un administrateur")
public class UserUpdateRequest {

    @Schema(description = "Nom complet (2 à 100 caractères après trim)", example = "Moussa Ndiaye")
    private String name;

    @Schema(description = "Adresse email unique (254 caractères max)", example = "moussa.ndiaye@exemple.local")
    private String email;

    @Schema(description = "Nouveau mot de passe optionnel (si omis, le hachage existant est conservé ; s'il est fourni, 8 à 72 caractères Unicode)", example = "NouveauMotDePasse!2026")
    private String password;

    @JsonIgnore
    @Schema(hidden = true)
    private boolean passwordProvided;

    @Schema(description = "Rôle de l'utilisateur (USER ou ADMIN)", example = "ADMIN")
    private Role role;

    @JsonSetter("password")
    public void setPassword(String password) {
        this.password = password;
        this.passwordProvided = true;
    }
}
