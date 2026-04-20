package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.response.ApiErrorResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ChatNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleChatNotFound(ChatNotFoundException e) {
        ApiErrorResponse error = new ApiErrorResponse(
            e.getMessage(),
            "CHAT_NOT_FOUND",
            e.getClass().getName(),
            e.getMessage(),
            List.of()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(LinkNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleLinkNotFound(LinkNotFoundException e) {
        ApiErrorResponse error = new ApiErrorResponse(
            e.getMessage(),
            "LINK_NOT_FOUND",
            e.getClass().getName(),
            e.getMessage(),
            List.of()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(LinkAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleLinkAlreadyExists(LinkAlreadyExistsException e) {
        ApiErrorResponse error = new ApiErrorResponse(
            e.getMessage(),
            "LINK_ALREADY_EXISTS",
            e.getClass().getName(),
            e.getMessage(),
            List.of()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(UnsupportedLinkException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsupportedLink(UnsupportedLinkException e) {
        ApiErrorResponse error = new ApiErrorResponse(
            e.getMessage(),
            "UNSUPPORTED_LINK",
            e.getClass().getName(),
            e.getMessage(),
            List.of()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String description = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));
        ApiErrorResponse error = new ApiErrorResponse(
            description,
            "VALIDATION_ERROR",
            ex.getClass().getName(),
            ex.getMessage(),
            List.of()
        );
        return ResponseEntity.badRequest().body(error);
    }
}
