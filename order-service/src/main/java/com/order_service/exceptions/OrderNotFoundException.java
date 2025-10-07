package com.order_service.exceptions;

import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
/**
 * Custom exception thrown when an Order ID is not found in the database.
 * This is caught by the Controller to return a clean HTTP 404 (Not Found) response.
 */

@ResponseStatus(HttpStatus.NOT_FOUND)
public class OrderNotFoundException extends RuntimeException {
	public OrderNotFoundException(String message) {
        super(message);
    }

    //public OrderNotFoundException(String message, Throwable cause) {
      //  super(message, cause);
    //}
}
