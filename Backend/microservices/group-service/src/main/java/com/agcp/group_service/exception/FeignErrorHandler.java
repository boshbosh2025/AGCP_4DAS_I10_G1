package com.agcp.group_service.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// Erreurs lors des appels OpenFeign vers les AUTRES microservices (MS2 Profiling, MS4 ML...)
@RestControllerAdvice
public class FeignErrorHandler {

    // La reponse du service appele ne peut pas etre convertie -> 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> handleDecode(DecodeException e) {
        return build(HttpStatus.BAD_GATEWAY, "Reponse illisible du microservice appele");
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeign(FeignException e) {
        // Le service appele a REFUSE la demande (400, 404, 422...) -> on renvoie le meme code
        if (e.status() >= 400 && e.status() < 500) {
            HttpStatus status = HttpStatus.resolve(e.status());
            return build(status != null ? status : HttpStatus.BAD_REQUEST,
                    "Requete refusee par le microservice appele : " + e.contentUTF8());
        }
        // Le service appele est arrete, injoignable ou en erreur (5xx) -> 503
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Microservice appele indisponible : " + e.getMessage());
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}