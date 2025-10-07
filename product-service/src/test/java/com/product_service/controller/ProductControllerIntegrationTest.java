package com.product_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.product_service.config.SecurityConfig; // Your custom security config
import com.product_service.dto.ProductRequest;
import com.product_service.exception.ProductNotFoundException;
import com.product_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// FIX: Exclude all security configuration to prevent context loading failure.
@WebMvcTest(
    controllers = ProductController.class,
    excludeAutoConfiguration = {
        SecurityAutoConfiguration.class, // Excludes basic Spring Security
        OAuth2ResourceServerAutoConfiguration.class // Excludes OAuth2 setup (the main culprit)
    },
    // Also ensures the specific SecurityConfig class is ignored if it's annotated with @Configuration
    excludeFilters = @Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = SecurityConfig.class
    )
)
public class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // Used to simulate HTTP requests

    @Autowired
    private ObjectMapper objectMapper; // Used to convert objects to/from JSON

    // Mock the Service layer so the test doesn't need to run the full database
    @MockBean
    private ProductService productService; 

    private static final String API_PATH = "/api/v1/products";
    private final ProductRequest mockRequest = new ProductRequest(
            "Test Monitor",
            "Test Description",
            new BigDecimal("399.99"),
            10
    );

    // --- C: Create Test ---
    @Test
    void createProduct_shouldReturn201Created() throws Exception {
        // Mock the service response
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(mockRequest);

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockRequest)))
                .andExpect(status().isCreated()) // Expect HTTP 201
                .andExpect(jsonPath("$.name", is("Test Monitor")));
    }

    // --- R: Read All Test ---
    @Test
    void getAllProducts_shouldReturn200OkAndList() throws Exception {
        // Mock the service response with a list of mock objects
        when(productService.getAllProducts()).thenReturn(Arrays.asList(mockRequest));

        mockMvc.perform(get(API_PATH)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$.length()", is(1)))
                .andExpect(jsonPath("$[0].name", is("Test Monitor")));
    }

    // --- R: Read By ID Test (Success) ---
    @Test
    void getProductById_shouldReturn200Ok() throws Exception {
        // Mock service success
        when(productService.getProductById(1L)).thenReturn(mockRequest);

        mockMvc.perform(get(API_PATH + "/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Test Monitor")));
    }

    // --- R: Read By ID Test (Failure - 404) ---
    @Test
    void getProductById_shouldReturn404NotFound() throws Exception {
        // Mock service failure (throwing the exception we mapped to 404)
        when(productService.getProductById(99L)).thenThrow(new ProductNotFoundException("Not Found"));

        mockMvc.perform(get(API_PATH + "/{id}", 99L))
                .andExpect(status().isNotFound()); // Expect HTTP 404
    }

    // --- U: Update Test ---
    @Test
    void updateProduct_shouldReturn200Ok() throws Exception {
        ProductRequest updatedRequest = new ProductRequest("New Name", "Desc", new BigDecimal("100.00"), 5);
        
        // Mock service success
        when(productService.updateProduct(any(Long.class), any(ProductRequest.class))).thenReturn(updatedRequest);

        mockMvc.perform(put(API_PATH + "/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedRequest)))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$.name", is("New Name")));
    }

    // --- D: Delete Test (Success) ---
    @Test
    void deleteProduct_shouldReturn204NoContent() throws Exception {
        // Mock service success (no return value, just verify no exception is thrown)
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete(API_PATH + "/{id}", 1L))
                .andExpect(status().isNoContent()); // Expect HTTP 204
    }

    // --- D: Delete Test (Failure - 404) ---
    @Test
    void deleteProduct_shouldReturn404NotFound() throws Exception {
        // Mock service failure
        doThrow(new ProductNotFoundException("Not Found")).when(productService).deleteProduct(99L);

        mockMvc.perform(delete(API_PATH + "/{id}", 99L))
                .andExpect(status().isNotFound());
    }
}