package com.mpokket.mpokket.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleUserNotFound(
            UserNotFoundException ex,
            HttpServletRequest request) {

        return ErrorResponse.builder()
                .message(ex.getMessage())
                .requestId(request.getHeader("X-Request-Id"))
                .timestamp(Instant.now())
                .build();
    }

    @ExceptionHandler(DuplicateUserException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicate(
            DuplicateUserException ex,
            HttpServletRequest request) {

        return ErrorResponse.builder()
                .message(ex.getMessage())
                .requestId(request.getHeader("X-Request-Id"))
                .timestamp(Instant.now())
                .build();
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGeneric(
            Exception ex,
            HttpServletRequest request) {

        return ErrorResponse.builder()
                .message("Internal server error")
                .requestId(request.getHeader("X-Request-Id"))
                .timestamp(Instant.now())
                .build();
    }
}