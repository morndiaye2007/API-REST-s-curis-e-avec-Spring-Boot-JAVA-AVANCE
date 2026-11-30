package com.example.exam_java.exception;

/**
 * Exception levée lorsqu'un email normalisé est déjà utilisé par un autre compte (HTTP 409).
 */
public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
