package com.example.exam_java.security;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Base64;

/**
 * Propriétés de configuration JWT externalisées via variables d'environnement.
 */
@Component
@ConfigurationProperties(prefix = "app.jwt")
@Getter
@Setter
public class JwtProperties {

    private String secretBase64;
    private long ttlSeconds = 900;

    @PostConstruct
    public void validate() {
        if (secretBase64 == null || secretBase64.isBlank()) {
            throw new IllegalStateException("La variable JWT_SECRET_BASE64 est obligatoire.");
        }
        final byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(secretBase64.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("JWT_SECRET_BASE64 n'est pas une chaîne Base64 valide.", ex);
        }
        if (decoded.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET_BASE64 doit contenir au moins 32 octets aléatoires après décodage Base64."
            );
        }
        if (ttlSeconds <= 0) {
            throw new IllegalStateException("JWT_TTL_SECONDS doit être strictement positif.");
        }
    }
}
