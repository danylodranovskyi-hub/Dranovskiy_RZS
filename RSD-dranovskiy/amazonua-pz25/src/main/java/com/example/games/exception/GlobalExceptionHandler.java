package com.example.games.exception;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(GameNotFoundException.class)
  public ResponseEntity<ErrorResponse> notFound(GameNotFoundException ex){ return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404,"Not Found",ex.getMessage())); }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> bad(MethodArgumentNotValidException ex){ List<String> d=ex.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).toList(); return ResponseEntity.badRequest().body(ErrorResponse.of(400,"Bad Request","Validation failed",d)); }
}
