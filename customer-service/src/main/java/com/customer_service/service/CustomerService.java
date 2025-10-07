package com.customer_service.service;

import com.customer_service.dto.CustomerRequest;
import com.customer_service.exception.CustomerNotFoundException;
import com.customer_service.model.Customer;
import com.customer_service.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * C: Creates a new customer record by mapping the request DTO to the entity.
     * Uses the no-arg constructor and setters for clean DTO-to-Entity conversion.
     */
    public Customer createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setEmail(request.getEmail());
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setPhone(request.getPhone());
        
        // Set creation and update timestamps to align with t_customer table schema
        Instant now = Instant.now();
        customer.setCreatedAt(now); 
        customer.setUpdatedAt(now); 
        
        return customerRepository.save(customer);
    }

    /**
     * R: Retrieves a customer by ID, throwing 404 if not found.
     */
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
    }

    /**
     * R: Retrieves all customer records.
     */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    /**
     * U: Updates an existing customer record, throwing 404 if not found.
     */
    public Customer updateCustomer(Long id, CustomerRequest request) {
        Customer customerToUpdate = getCustomerById(id); // Throws 404 if not found
        
        customerToUpdate.setFirstName(request.getFirstName());
        customerToUpdate.setLastName(request.getLastName());
        customerToUpdate.setPhone(request.getPhone());
        
        // Update the 'updatedAt' timestamp
        customerToUpdate.setUpdatedAt(Instant.now());
        
        return customerRepository.save(customerToUpdate);
    }

    /**
     * D: Deletes a customer record, throwing 404 if not found.
     */
    public void deleteCustomer(Long id) {
        Customer customerToDelete = getCustomerById(id); // Throws 404 if not found
        customerRepository.delete(customerToDelete);
    }
}
