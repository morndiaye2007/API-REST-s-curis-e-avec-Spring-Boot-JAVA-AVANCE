package com.example.exam_java.service;

import com.example.exam_java.entity.Role;
import com.example.exam_java.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validateur et normalisateur centralisé pour les données d'entrée.
 */
@Component
public class InputValidator {

    private static final Pattern LOCAL_PART_PATTERN =
            Pattern.compile("^[a-z0-9!#$%&'*+/=?^_`{|}~-]+(\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*$");
    private static final Pattern DOMAIN_LABEL_PATTERN =
            Pattern.compile("^[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?$");
    private static final Pattern TLD_PATTERN =
            Pattern.compile("^[a-z]{2,63}$");

    public String normalizeEmail(String rawEmail) {
        return rawEmail == null ? null : rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    public String validateAndNormalizeName(String rawName, Map<String, String> errors) {
        if (rawName == null) {
            errors.put("name", "Le nom est obligatoire");
            return null;
        }
        String trimmed = rawName.trim();
        if (trimmed.isEmpty()) {
            errors.put("name", "Le nom ne doit pas être vide");
            return null;
        }
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            errors.put("name", "Le nom doit contenir entre 2 et 100 caractères");
            return null;
        }
        return trimmed;
    }

    public String validateAndNormalizeEmail(String rawEmail, Map<String, String> errors) {
        String normalized = normalizeEmail(rawEmail);
        if (normalized == null || normalized.isEmpty()) {
            errors.put("email", "L'email est obligatoire");
            return null;
        }
        if (normalized.length() > 254) {
            errors.put("email", "L'email ne doit pas dépasser 254 caractères");
            return null;
        }
        if (!isValidEmail(normalized)) {
            errors.put("email", "Le format de l'email est invalide");
            return null;
        }
        return normalized;
    }

    public void validatePassword(String rawPassword, boolean required, Map<String, String> errors) {
        if (rawPassword == null) {
            if (required) {
                errors.put("password", "Le mot de passe est obligatoire");
            }
            return;
        }
        int codePoints = rawPassword.codePointCount(0, rawPassword.length());
        if (codePoints < 8) {
            errors.put("password", "Le mot de passe doit contenir au moins 8 caractères");
        } else if (codePoints > 72) {
            errors.put("password", "Le mot de passe ne doit pas dépasser 72 caractères");
        }
    }

    public Role validateRole(Role role, Map<String, String> errors) {
        if (role == null) {
            errors.put("role", "Le rôle est obligatoire (USER ou ADMIN)");
            return null;
        }
        return role;
    }

    public String validateDescription(String description, Map<String, String> errors) {
        if (description == null) {
            return null;
        }
        if (description.length() > 1000) {
            errors.put("description", "La description ne doit pas dépasser 1000 caractères");
            return null;
        }
        return description;
    }

    public BigDecimal validatePrice(BigDecimal price, Map<String, String> errors) {
        if (price == null) {
            errors.put("price", "Le prix est obligatoire");
            return null;
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            errors.put("price", "Le prix doit être strictement positif");
            return null;
        }
        if (price.scale() > 2) {
            errors.put("price", "Le prix doit comporter au plus deux décimales");
            return null;
        }
        return price;
    }

    public void throwIfErrors(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException("Données invalides", errors);
        }
    }

    public Map<String, String> newErrorsMap() {
        return new LinkedHashMap<>();
    }

    private boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@') || atIndex == email.length() - 1) {
            return false;
        }
        String localPart = email.substring(0, atIndex);
        String domain = email.substring(atIndex + 1);

        if (localPart.length() > 64 || domain.length() > 253) {
            return false;
        }
        if (!LOCAL_PART_PATTERN.matcher(localPart).matches()) {
            return false;
        }

        String[] labels = domain.split("\\.", -1);
        if (labels.length < 2) {
            return false;
        }
        for (int i = 0; i < labels.length; i++) {
            String label = labels[i];
            if (label.isEmpty() || label.length() > 63 || !DOMAIN_LABEL_PATTERN.matcher(label).matches()) {
                return false;
            }
            if (i == labels.length - 1 && !TLD_PATTERN.matcher(label).matches()) {
                return false;
            }
        }
        return true;
    }
}
