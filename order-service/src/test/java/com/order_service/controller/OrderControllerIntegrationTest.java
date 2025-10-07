package com.order_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.order_service.dto.OrderRequest;
import com.order_service.exceptions.OrderNotFoundException;
import com.order_service.model.Order;
import com.order_service.services.OrderService;

import org.junit.jupiter.api.BeforeEach;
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
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


// FIX: Exclude all security configuration to prevent context loading failure in MockMvc
@WebMvcTest(
    controllers = OrderController.class,
    excludeAutoConfiguration = {
        SecurityAutoConfiguration.class, 
        OAuth2ResourceServerAutoConfiguration.class // Crucial for ignoring JWT/OAuth2 setup
    },
    // Assuming your SecurityConfig class might be in com.order_service.config
    excludeFilters = @Filter(
        type = FilterType.REGEX,
        pattern = "com\\.order_service\\.config\\..*" 
    )
)
public class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc; 

    @Autowired
    private ObjectMapper objectMapper;

    // Mock the Service layer for isolation
    @MockBean
    private OrderService orderService; 

    private static final String API_PATH = "/api/v1/orders";
    private OrderRequest mockOrderRequest;
    private Order mockOrder;

    @BeforeEach
    void setUp() {
        // FIX: Using setters to initialize OrderRequest to avoid compilation errors 
        // with Lombok's @AllArgsConstructor in the test context.
        mockOrderRequest = new OrderRequest();
        mockOrderRequest.setProductId("TEST-SKU-100");
        mockOrderRequest.setQuantity(3);
        mockOrderRequest.setPrice(new BigDecimal("199.99"));

        mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setProductId(mockOrderRequest.getProductId());
        mockOrder.setQuantity(mockOrderRequest.getQuantity());
        mockOrder.setPrice(mockOrderRequest.getPrice());
        mockOrder.setStatus("PENDING");
        mockOrder.setOrderDate(Instant.now());
    }

    // -------------------------------------------------------------------------
    // C: Create Test (placeOrder)
    // -------------------------------------------------------------------------

    @Test
    void placeOrder_shouldReturn201Created() throws Exception {
        // Mock the service to return the successful order
        when(orderService.placeOrder(any(OrderRequest.class))).thenReturn(mockOrder);

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockOrderRequest)))
                .andExpect(status().isCreated()) // Expect HTTP 201
                .andExpect(jsonPath("$.productId", is("TEST-SKU-100")))
                .andExpect(jsonPath("$.quantity", is(3)));
    }

    // -------------------------------------------------------------------------
    // R: Read Tests
    // -------------------------------------------------------------------------

    @Test
    void getAllOrders_shouldReturn200OkAndList() throws Exception {
        // Mock the service response with a list of one mock object
        List<Order> mockList = Arrays.asList(mockOrder);
        when(orderService.getAllOrders()).thenReturn(mockList);

        mockMvc.perform(get(API_PATH)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$.length()", is(1)))
                // Note: mockOrder.getId() is Long, so we convert to int for JSON comparison
                .andExpect(jsonPath("$[0].id", is(mockOrder.getId().intValue()))); 
    }

    @Test
    void getOrderById_shouldReturn200Ok() throws Exception {
        // Mock service success
        when(orderService.getOrderById(1L)).thenReturn(mockOrder);

        mockMvc.perform(get(API_PATH + "/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId", is(mockOrder.getProductId())));
    }

    @Test
    void getOrderById_shouldReturn404NotFound() throws Exception {
        // Mock service failure (throwing the custom exception)
        when(orderService.getOrderById(99L)).thenThrow(new OrderNotFoundException("Order Not Found"));

        mockMvc.perform(get(API_PATH + "/{id}", 99L))
                .andExpect(status().isNotFound()); // Expect HTTP 404
    }

    // -------------------------------------------------------------------------
    // U: Update Test (cancelOrder)
    // -------------------------------------------------------------------------

    @Test
    void cancelOrder_shouldReturn200Ok() throws Exception {
        // Create a canceled version of the mock order
        Order cancelledOrder = new Order();
        cancelledOrder.setId(1L);
        cancelledOrder.setStatus("CANCELLED");
        
        // Mock service success
        when(orderService.cancelOrder(eq(1L))).thenReturn(cancelledOrder);

        mockMvc.perform(put(API_PATH + "/{id}/cancel", 1L))
                .andExpect(status().isOk()) // Expect HTTP 200
                .andExpect(jsonPath("$.status", is("CANCELLED")));
    }

    @Test
    void cancelOrder_shouldReturn404NotFound() throws Exception {
        // Mock service failure
        when(orderService.cancelOrder(eq(99L))).thenThrow(new OrderNotFoundException("Order Not Found"));

        mockMvc.perform(put(API_PATH + "/{id}/cancel", 99L))
                .andExpect(status().isNotFound()); // Expect HTTP 404
    }

    // -------------------------------------------------------------------------
    // D: Delete Tests
    // -------------------------------------------------------------------------

    @Test
    void deleteOrder_shouldReturn204NoContent() throws Exception {
        // Mock service success (returns void, so use doNothing)
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete(API_PATH + "/{id}", 1L))
                .andExpect(status().isNoContent()); // Expect HTTP 204
    }

    @Test
    void deleteOrder_shouldReturn404NotFound() throws Exception {
        // Mock service failure (throwing the custom exception)
        doThrow(new OrderNotFoundException("Order Not Found")).when(orderService).deleteOrder(99L);

        mockMvc.perform(delete(API_PATH + "/{id}", 99L))
                .andExpect(status().isNotFound());
    }
}
