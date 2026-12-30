package com.agcp.group_service.exception;

// Lancee quand un projet ou un groupe n'existe pas -> 404 Not Found
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}