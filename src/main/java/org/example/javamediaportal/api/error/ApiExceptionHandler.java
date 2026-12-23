package org.example.javamediaportal.api.error;

import java.util.Map;
import java.util.TreeMap;
import org.example.javamediaportal.service.exception.CommentNotFoundException;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.example.javamediaportal.service.exception.DuplicateEpisodeNumberException;
import org.example.javamediaportal.service.exception.InvalidCommentParentException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({ContentNotFoundException.class, CommentNotFoundException.class})
    public ResponseEntity<ApiError> notFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("NOT_FOUND", exception.getMessage(), Map.of()));
    }

    @ExceptionHandler(InvalidCommentParentException.class)
    public ResponseEntity<ApiError> invalidCommentParent(InvalidCommentParentException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("NOT_FOUND", exception.getMessage(), Map.of()));
    }

    @ExceptionHandler(DuplicateEpisodeNumberException.class)
    public ResponseEntity<ApiError> duplicateEpisode(DuplicateEpisodeNumberException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_ERROR", exception.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException exception) {
        Map<String, String> details = new TreeMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                details.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_ERROR", "Invalid request", details));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> invalidJson(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("INVALID_JSON", "Malformed JSON or invalid field type", Map.of()));
    }
}
