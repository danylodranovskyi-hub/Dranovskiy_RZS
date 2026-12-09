package com.example.sales.web.error;

import com.example.sales.application.NoSalesFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Централізована обробка помилок: коректні HTTP-коди зі зрозумілим тілом
 * замість сирого 500.
 */
// Відповідає за: перетворення помилок на коректні HTTP-коди (400 тощо).
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Помилки валідації тіла (POST /sales) → 400 зі списком полів. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> body = baseBody(HttpStatus.BAD_REQUEST, "Validation failed");
        body.put("fields", fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    /** Некоректний параметр (напр. month=2026-13 або дата) → 400. */
    @ExceptionHandler({DateTimeParseException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, Object>> handleBadParameter(Exception ex) {
        Map<String, Object> body = baseBody(HttpStatus.BAD_REQUEST,
                "Invalid parameter format: " + ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    /** Некоректне/нечитабельне тіло JSON (напр. дата "not-a-date") → 400. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        Map<String, Object> body = baseBody(HttpStatus.BAD_REQUEST,
                "Malformed request body: " + ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    /** Немає жодного запису за період — звіт формувати ні з чого → 404. */
    @ExceptionHandler(NoSalesFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoSalesFound(NoSalesFoundException ex) {
        Map<String, Object> body = baseBody(HttpStatus.NOT_FOUND, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    private Map<String, Object> baseBody(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return body;
    }
}
