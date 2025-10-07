package com.customer_service.controller;

import com.customer_service.dto.CustomerRequest;
import com.customer_service.model.Customer;
import com.customer_service.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Customer CRUD operations.
 * Handles all HTTP requests for creating, retrieving, updating, and deleting customers.
 */
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * C: Create new customer
     * POST /api/v1/customers
     * Returns HTTP 201 CREATED
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer createCustomer(@RequestBody CustomerRequest request) {
        return customerService.createCustomer(request);
    }

    /**
     * R: Get customer by ID
     * GET /api/v1/customers/{id}
     * Returns HTTP 200 OK or 404 NOT FOUND (handled by CustomerNotFoundException)
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Customer getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    /**
     * R: Get all customers
     * GET /api/v1/customers
     * Returns HTTP 200 OK
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    /**
     * U: Update existing customer
     * PUT /api/v1/customers/{id}
     * Returns HTTP 200 OK or 404 NOT FOUND
     */
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Customer updateCustomer(@PathVariable Long id, @RequestBody CustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }

    /**
     * D: Delete customer
     * DELETE /api/v1/customers/{id}
     * Returns HTTP 204 NO CONTENT or 404 NOT FOUND
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
    }
}

