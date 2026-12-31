package com.samplebank.creditrating;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

@RestControllerAdvice
class ApiErrors {
    record Problem(String code, String message) {}

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class, IllegalArgumentException.class})
    ResponseEntity<Problem> invalid() {
        return ResponseEntity.badRequest().body(new Problem("INVALID_INPUT", "Check all required fields and formats."));
    }

    @ExceptionHandler(Failure.class)
    ResponseEntity<Problem> fail(Failure ex) {
        return ResponseEntity.status(ex.status).body(new Problem(ex.code, ex.getMessage()));
    }

    @ExceptionHandler(RestClientException.class)
    ResponseEntity<Problem> downstream() {
        return ResponseEntity.status(503).body(new Problem("SERVICE_UNAVAILABLE", "Check that the rating and card services are running."));
    }
}

class Failure extends RuntimeException {
    final int status;
    final String code;
    Failure(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
