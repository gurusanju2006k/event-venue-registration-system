package com.bms.evrms;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ErrorHandler {
  @ExceptionHandler(ApiError.class)
  public ResponseEntity<Map<String, String>> error(ApiError e) {
    return ResponseEntity.status(e.getStatus()).body(Map.of("message", e.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException e) {
    var f = e.getBindingResult().getFieldError();
    return ResponseEntity.badRequest()
        .body(
            Map.of(
                "message",
                f == null ? "Invalid input" : f.getField() + " " + f.getDefaultMessage()));
  }

  @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
  public ResponseEntity<Map<String, String>> unreadable(Exception e) {
    return ResponseEntity.badRequest().body(Map.of("message", "Invalid JSON, date or field type"));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<Map<String, String>> conflict(DataIntegrityViolationException e) {
    return ResponseEntity.status(409)
        .body(Map.of("message", "Duplicate code or referenced record"));
  }
}
