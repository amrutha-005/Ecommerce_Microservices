package com.customer_service.service;

import com.customer_service.dto.CustomerRequest;
import com.customer_service.exception.CustomerNotFoundException;
import com.customer_service.model.Customer;
import com.customer_service.repository.CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    // Mock the dependency (the Repository)
    @Mock
    private CustomerRepository customerRepository;

    // Inject the mocks into the actual service instance
    @InjectMocks
    private CustomerService customerService;

    private Customer mockCustomer;
    private CustomerRequest mockCustomerRequest;
    private Long TEST_ID = 1L;

    @BeforeEach
    void setUp() {
        // Setup a mock Customer object
        mockCustomer = new Customer(
            TEST_ID,
            "john.doe@test.com",
            "John",
            "Doe",
            "555-1234",
            Instant.now().minusSeconds(60),
            Instant.now().minusSeconds(60)
        );

        // Setup a mock Customer Request DTO
        mockCustomerRequest = new CustomerRequest(
            "jane.smith@test.com",
            "Jane",
            "Smith",
            "555-5678"
        );
    }

    // --- C: createCustomer Tests ---

    @Test
    void createCustomer_shouldSaveAndReturnNewCustomer() {
        // Mock: When save() is called, return the mock customer (simulating successful persistence)
        when(customerRepository.save(any(Customer.class))).thenReturn(mockCustomer);

        Customer result = customerService.createCustomer(mockCustomerRequest);

        // Verify: save was called exactly once
        verify(customerRepository, times(1)).save(any(Customer.class));

        // Assert: Fields are mapped correctly and timestamps are set
        assertEquals("John", result.getFirstName());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    // --- R: getCustomerById Tests ---

    @Test
    void getCustomerById_shouldReturnCustomer_whenIdExists() {
        // Mock: findById returns the existing customer
        when(customerRepository.findById(TEST_ID)).thenReturn(Optional.of(mockCustomer));

        Customer result = customerService.getCustomerById(TEST_ID);

        // Assert
        assertEquals(TEST_ID, result.getId());
        assertEquals("john.doe@test.com", result.getEmail());
    }

    @Test
    void getCustomerById_shouldThrowNotFoundException_whenIdDoesNotExist() {
        // Mock: findById returns empty
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // Assert Exception
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.getCustomerById(99L);
        });
    }

    @Test
    void getAllCustomers_shouldReturnListOfCustomers() {
        // Mock: findAll returns a list of customers
        List<Customer> customerList = Arrays.asList(mockCustomer, new Customer());
        when(customerRepository.findAll()).thenReturn(customerList);

        List<Customer> result = customerService.getAllCustomers();

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(mockCustomer));
    }

    // --- U: updateCustomer Tests ---

    @Test
    void updateCustomer_shouldUpdateFieldsAndTimestamp_whenIdExists() {
        // 1. Mock: findById returns the customer to be updated
        when(customerRepository.findById(TEST_ID)).thenReturn(Optional.of(mockCustomer));
        
        // 2. Mock: when save() is called, return the updated customer
        when(customerRepository.save(any(Customer.class))).thenReturn(mockCustomer);

        // Create update request
        CustomerRequest updateRequest = new CustomerRequest(
            mockCustomer.getEmail(), // Email is typically not updated
            "UpdatedJohn",
            "UpdatedDoe",
            "111-2222"
        );

        Customer result = customerService.updateCustomer(TEST_ID, updateRequest);

        // Verify: save was called and fields were updated
        verify(customerRepository, times(1)).save(any(Customer.class));
        assertEquals("UpdatedJohn", result.getFirstName());
        assertEquals("111-2222", result.getPhone());
        
        // The updatedAt timestamp should be newer than the createdAt timestamp
        assertTrue(result.getUpdatedAt().isAfter(result.getCreatedAt()));
    }

    @Test
    void updateCustomer_shouldThrowNotFoundException_whenIdDoesNotExist() {
        // Mock: findById returns empty
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // Assert Exception
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.updateCustomer(99L, mockCustomerRequest);
        });
        
        // Verify: save was never called
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // --- D: deleteCustomer Tests ---

    @Test
    void deleteCustomer_shouldSucceed_whenIdExists() {
        // 1. Mock: findById returns the customer to delete (used by getCustomerById inside delete)
        when(customerRepository.findById(TEST_ID)).thenReturn(Optional.of(mockCustomer));

        // 2. Call the delete method
        customerService.deleteCustomer(TEST_ID);

        // 3. Verify: delete was called exactly once on the mock customer
        verify(customerRepository, times(1)).delete(mockCustomer);
    }

    @Test
    void deleteCustomer_shouldThrowNotFoundException_whenIdDoesNotExist() {
        // 1. Mock: findById returns empty
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // 2. Assert Exception
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.deleteCustomer(99L);
        });

        // 3. Verify: delete was NEVER called
        verify(customerRepository, never()).delete(any(Customer.class));
    }
}

