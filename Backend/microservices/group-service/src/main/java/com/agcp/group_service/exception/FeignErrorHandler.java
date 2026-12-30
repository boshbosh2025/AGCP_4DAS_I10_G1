package com.agcp.group_service.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class FeignErrorHandler {

    // Le service appele repond 404 : endpoint ou ressource introuvable
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(FeignException.NotFound e) {
        return build(HttpStatus.NOT_FOUND, "Ressource introuvable dans le microservice appele");
    }

    // La reponse du service appele ne peut pas etre convertie
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> handleDecode(DecodeException e) {
        return build(HttpStatus.BAD_GATEWAY, "Reponse illisible du microservice appele");
    }

    // Le service appele est arrete ou injoignable
    @ExceptionHandler({RetryableException.class, FeignException.class})
    public ResponseEntity<Map<String, Object>> handleUnavailable(FeignException e) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Microservice Profiling indisponible : " + e.getMessage());
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        ));
    }
}