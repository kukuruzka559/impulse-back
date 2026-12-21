package org.example.impulseback.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<?> notFound(RuntimeException e, HttpServletRequest r) {
        return body(404, "Not Found", e.getMessage(), r);
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<?> conflict(RuntimeException e, HttpServletRequest r) {
        return body(409, "Conflict", e.getMessage(), r);
    }

    @ExceptionHandler(ForbiddenException.class)
    ResponseEntity<?> forbidden(RuntimeException e, HttpServletRequest r) {
        return body(403, "Forbidden", e.getMessage(), r);
    }

    @ExceptionHandler(BadRequestException.class)
    ResponseEntity<?> badRequest(RuntimeException e, HttpServletRequest r) {
        return body(400, "Bad Request", e.getMessage(), r);
    }

    @ExceptionHandler(UnauthorizedException.class)
    ResponseEntity<?> unauthorized(RuntimeException e, HttpServletRequest r) {
        return body(401, "Unauthorized", e.getMessage(), r);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> invalid(MethodArgumentNotValidException e, HttpServletRequest r) {
        return body(400, "Bad Request", e.getBindingResult().getFieldErrors().stream().findFirst().map(x -> x.getField() + ": " + x.getDefaultMessage()).orElse("Invalid request"), r);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<?> uploadTooLarge(MaxUploadSizeExceededException e, HttpServletRequest r) {
        return body(400, "Bad Request", "Uploaded file exceeds the maximum allowed size", r);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> other(Exception e, HttpServletRequest r) {
        log.error("Unhandled exception while handling {} {}", r.getMethod(), r.getRequestURI(), e);
        return body(500, "Internal Server Error", "Unexpected error", r);
    }

    private ResponseEntity<?> body(int status, String error, String message, HttpServletRequest r) {
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now(), "status", status, "error", error, "message", message, "path", r.getRequestURI()));
    }
}
