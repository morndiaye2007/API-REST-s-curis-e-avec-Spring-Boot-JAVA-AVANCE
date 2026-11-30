package com.example.exam_java.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Représentation d'un produit retournée par l'API.
 */
@Schema(description = "Informations d'un produit")
public record ProductResponse(
        @Schema(description = "Identifiant unique du produit", example = "1")
        Long id,

        @Schema(description = "Nom du produit", example = "Clavier mécanique")
        String name,

        @Schema(description = "Description du produit", example = "Clavier AZERTY rétroéclairé")
        String description,

        @Schema(description = "Prix du produit", example = "79.99")
        BigDecimal price
) {
}
