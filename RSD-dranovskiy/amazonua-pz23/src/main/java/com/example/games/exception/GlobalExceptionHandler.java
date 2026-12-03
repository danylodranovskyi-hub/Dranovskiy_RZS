package com.example.games.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(GameNotFoundException ex){ return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404,"Not Found", ex.getMessage())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex){
        List<String> details = ex.getBindingResult().getFieldErrors().stream().map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        return ResponseEntity.badRequest().body(ErrorResponse.of(400,"Bad Request","Validation failed", details));
    }
}
