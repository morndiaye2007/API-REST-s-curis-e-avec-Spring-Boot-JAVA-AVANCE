package com.example.exam_java.exception;

/**
 * Exception levée lors d'un échec d'authentification (HTTP 401).
 */
public class AuthenticationFailedException extends RuntimeException {
    public AuthenticationFailedException(String message) {
        super(message);
    }
}
