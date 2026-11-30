package com.example.exam_java.security;

import com.example.exam_java.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

/**
 * Service de génération et de validation des jetons JWT (HS256).
 */
@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long ttlSeconds;
    private final Clock clock;

    @Autowired
    public JwtService(JwtProperties properties) {
        this(properties, Clock.systemUTC());
    }

    public JwtService(JwtProperties properties, Clock clock) {
        byte[] keyBytes = Base64.getDecoder().decode(properties.getSecretBase64().trim());
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.ttlSeconds = properties.getTtlSeconds();
        this.clock = clock;
    }

    public String generateToken(User user) {
        Instant now = clock.instant();
        Instant expiration = now.plusSeconds(ttlSeconds);
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public Long extractAndValidateUserId(String token) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(secretKey)
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token);

        String algorithm = jws.getHeader().getAlgorithm();
        if (!"HS256".equals(algorithm)) {
            throw new JwtException("Algorithme JWT non autorisé");
        }

        String subject = jws.getPayload().getSubject();
        if (subject == null || subject.isBlank()) {
            throw new JwtException("Sujet JWT manquant");
        }
        return Long.parseLong(subject);
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }
}
