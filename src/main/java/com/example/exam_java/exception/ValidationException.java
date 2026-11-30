package com.example.exam_java.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exception levée lorsque les données métier ou de validation sont invalides (HTTP 400).
 */
public class ValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public ValidationException(String field, String fieldError) {
        this("Données invalides", Map.of(field, fieldError));
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
