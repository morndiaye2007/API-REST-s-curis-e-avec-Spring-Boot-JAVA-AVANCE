package com.example.exam_java.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Requête de création ou de modification d'un produit.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Données d'un produit")
public class ProductRequest {

    @Schema(description = "Nom du produit (2 à 100 caractères après trim)", example = "Clavier mécanique")
    private String name;

    @Schema(description = "Description facultative (1000 caractères max)", example = "Clavier AZERTY rétroéclairé")
    private String description;

    @Schema(description = "Prix strictement positif avec au plus 2 décimales", example = "79.99")
    private BigDecimal price;
}
