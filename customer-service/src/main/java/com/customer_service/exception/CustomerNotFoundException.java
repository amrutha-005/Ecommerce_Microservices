package com.customer_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception to be thrown when a Customer is not found by ID.
 * The @ResponseStatus annotation instructs Spring to automatically map this 
 * exception to an HTTP 404 Not Found response, maintaining clean controller code.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(String message) {
        super(message);
    }
}

