package com.product_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
	/**
     * Handles exceptions thrown when method arguments annotated with @Valid fail validation.
     * This typically occurs when a POST/PUT request body fails constraints (like @NotNull, @Min)
     * defined in a DTO (e.g., ProductRequest).
     * * @param ex The MethodArgumentNotValidException thrown by Spring.
     * @return A ResponseEntity with HttpStatus 400 (Bad Request) and a map of field errors.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        
        // 1. Create a map to hold all validation errors (field name and default message)
        Map<String, String> errors = new HashMap<>();
        
        // 2. Iterate over all errors in the exception result
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        // 3. Return the 400 status code with the detailed map of errors
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    // You can add more @ExceptionHandler methods here to handle other exceptions,
    // such as database errors or custom exceptions, as needed.
}
