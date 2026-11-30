package com.example.exam_java.exception;

/**
 * Exception levée lorsqu'une ressource demandée est introuvable (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
