package com.bibliotheque.reservationservice.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduit les erreurs des appels OpenFeign vers Livres. */
@RestControllerAdvice
public class FeignExceptionHandler {

    // Livre inexistant -> 404
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> livreIntrouvable(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Livre introuvable");
    }

    // JSON de Livres illisible -> 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> reponseIllisible(DecodeException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Reponse illisible du service LIVRE");
    }

    // Livres arrete ou absent d'Eureka -> 503
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> serviceIndisponible(FeignException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Service LIVRE indisponible");
    }
}
