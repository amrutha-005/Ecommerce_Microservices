package com.customer_service.controller;

import com.customer_service.dto.CustomerRequest;
import com.customer_service.exception.CustomerNotFoundException;
import com.customer_service.model.Customer;
import com.customer_service.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
// Note: We assume security is configured to allow access to this path for local testing.
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests focusing on the CustomerController using MockMvc.
 * This ensures the HTTP layer (request mapping, JSON conversion, status codes) 
 * works correctly, mocking the underlying CustomerService logic.
 */
@WebMvcTest(CustomerController.class)
class CustomerControllerIntegrationTest {

    private static final String API_PATH = "/api/v1/customers";

    @Autowired
    private MockMvc mockMvc; // Used to simulate HTTP requests

    @Autowired
    private ObjectMapper objectMapper; // Used to convert objects to JSON

    // Mock the service layer, as we only want to test the controller's functionality
    @MockBean 
    private CustomerService customerService;

    private Customer mockCustomer;
    private CustomerRequest mockCustomerRequest;
    private Long TEST_ID = 1L;

    @BeforeEach
    void setUp() {
        // Setup mock data for Customer Entity (Simulating data returned from the service)
        Instant now = Instant.now();
        mockCustomer = new Customer(
            TEST_ID,
            "test@email.com",
            "Integration",
            "Test",
            "123-456-7890",
            now.minusSeconds(100),
            now
        );

        // Setup mock data for incoming Request DTO
        mockCustomerRequest = new CustomerRequest(
            "new@email.com",
            "New",
            "Customer",
            "987-654-3210"
        );
    }

    // --- C: POST /api/v1/customers ---

    @Test
    void createCustomer_shouldReturn201CreatedAndNewCustomer() throws Exception {
        // Mock service success: Service returns the created Customer entity
        when(customerService.createCustomer(any(CustomerRequest.class))).thenReturn(mockCustomer);

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockCustomerRequest)))
                .andExpect(status().isCreated()) // Expect HTTP 201
                .andExpect(jsonPath("$.email").value(mockCustomer.getEmail()))
                .andExpect(jsonPath("$.firstName").value(mockCustomer.getFirstName()));
        
        // Verify that the service was called once
        verify(customerService, times(1)).createCustomer(any(CustomerRequest.class));
    }

    // --- R: GET /api/v1/customers/{id} ---

    @Test
    void getCustomerById_shouldReturn200OkAndCustomer_whenFound() throws Exception {
        // Mock service success
        when(customerService.getCustomerById(TEST_ID)).thenReturn(mockCustomer);

        mockMvc.perform(get(API_PATH + "/{id}", TEST_ID))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$.id").value(TEST_ID))
                .andExpect(jsonPath("$.email").value(mockCustomer.getEmail()));
    }

    @Test
    void getCustomerById_shouldReturn404NotFound_whenNotFound() throws Exception {
        // Mock service failure (throwing the custom exception)
        when(customerService.getCustomerById(99L)).thenThrow(new CustomerNotFoundException("Customer Not Found"));

        mockMvc.perform(get(API_PATH + "/{id}", 99L))
                .andExpect(status().isNotFound()); // Expect HTTP 404
    }

    // --- R: GET /api/v1/customers ---

    @Test
    void getAllCustomers_shouldReturn200OkAndList() throws Exception {
        // Mock service success
        List<Customer> customerList = Arrays.asList(mockCustomer, new Customer());
        when(customerService.getAllCustomers()).thenReturn(customerList);

        mockMvc.perform(get(API_PATH))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // --- U: PUT /api/v1/customers/{id} ---

    @Test
    void updateCustomer_shouldReturn200OkAndUpdatedCustomer() throws Exception {
        // Prepare the updated customer object that the service will return
        Customer updatedCustomer = new Customer(
            TEST_ID,
            mockCustomer.getEmail(),
            "UpdatedName",
            mockCustomer.getLastName(),
            "111-1111",
            mockCustomer.getCreatedAt(),
            Instant.now()
        );

        // Mock service success
        when(customerService.updateCustomer(eq(TEST_ID), any(CustomerRequest.class))).thenReturn(updatedCustomer);

        mockMvc.perform(put(API_PATH + "/{id}", TEST_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockCustomerRequest)))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$.firstName").value("UpdatedName"))
                .andExpect(jsonPath("$.phone").value("111-1111"));
    }

    @Test
    void updateCustomer_shouldReturn404NotFound_whenNotFound() throws Exception {
        // Mock service failure
        when(customerService.updateCustomer(eq(99L), any(CustomerRequest.class)))
                .thenThrow(new CustomerNotFoundException("Customer Not Found"));

        mockMvc.perform(put(API_PATH + "/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockCustomerRequest)))
                .andExpect(status().isNotFound()); // Expect HTTP 404
    }

    // --- D: DELETE /api/v1/customers/{id} ---

    @Test
    void deleteCustomer_shouldReturn204NoContent_whenSuccessful() throws Exception {
        // Mock service success (it returns void, so use doNothing)
        doNothing().when(customerService).deleteCustomer(TEST_ID);

        mockMvc.perform(delete(API_PATH + "/{id}", TEST_ID))
                .andExpect(status().isNoContent()); // Expect HTTP 204
        
        // Verify that the service method was actually called
        verify(customerService, times(1)).deleteCustomer(TEST_ID);
    }

    @Test
    void deleteCustomer_shouldReturn404NotFound_whenNotFound() throws Exception {
        // Mock service failure
        doThrow(new CustomerNotFoundException("Customer Not Found")).when(customerService).deleteCustomer(99L);

        mockMvc.perform(delete(API_PATH + "/{id}", 99L))
                .andExpect(status().isNotFound()); // Expect HTTP 404
        
        // Verify the service method was called
        verify(customerService, times(1)).deleteCustomer(99L);
    }
}

