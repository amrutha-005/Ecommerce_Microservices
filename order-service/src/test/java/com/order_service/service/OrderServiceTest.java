package com.order_service.service;

import com.order_service.dto.OrderRequest;
import com.order_service.exceptions.OrderNotFoundException;
import com.order_service.model.Order;
import com.order_service.repository.OrderRepository;
import com.order_service.services.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    // Mock the dependency (the Repository)
    @Mock
    private OrderRepository orderRepository;

    // Inject the mocks into the actual service instance
    @InjectMocks
    private OrderService orderService;

    private Order existingPendingOrder;
    private OrderRequest newOrderRequest;
    private String TEST_PRODUCT_ID = "test-sku-001";

    @BeforeEach
    void setUp() {
        // Mock data for an existing PENDING order
        existingPendingOrder = new Order();
        existingPendingOrder.setId(1L);
        existingPendingOrder.setProductId(TEST_PRODUCT_ID);
        existingPendingOrder.setQuantity(5);
        existingPendingOrder.setPrice(new BigDecimal("50.00"));
        existingPendingOrder.setStatus("PENDING");
        existingPendingOrder.setOrderDate(Instant.now().minusSeconds(3600)); // Older timestamp

        // FIX: Use setters to create the OrderRequest to avoid Lombok constructor issues
        newOrderRequest = new OrderRequest();
        newOrderRequest.setProductId(TEST_PRODUCT_ID);
        newOrderRequest.setQuantity(3); // Quantity to add/create
        newOrderRequest.setPrice(new BigDecimal("50.00"));
    }

    // --- C: placeOrder Tests ---

    @Test
    void placeOrder_shouldCreateNewOrder_whenNoPendingOrderExists() {
        // 1. Mock: findFirstBy... returns empty (No PENDING order exists)
        when(orderRepository.findFirstByProductIdAndStatus(TEST_PRODUCT_ID, "PENDING"))
                .thenReturn(Optional.empty());

        // 2. Mock: when save() is called, return the newly created order
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(2L); // Assign mock ID for verification
            return order;
        });

        Order result = orderService.placeOrder(newOrderRequest);

        // 3. Verify: save was called once
        verify(orderRepository, times(1)).save(any(Order.class));
        
        // 4. Assert: New order details
        assertEquals(3, result.getQuantity());
        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getId());
    }

    @Test
    void placeOrder_shouldMergeOrder_whenPendingOrderExists() {
        // 1. Mock: findFirstBy... returns the existing PENDING order
        when(orderRepository.findFirstByProductIdAndStatus(TEST_PRODUCT_ID, "PENDING"))
                .thenReturn(Optional.of(existingPendingOrder));
        
        // 2. Mock: when save() is called, return the updated existing order
        when(orderRepository.save(any(Order.class))).thenReturn(existingPendingOrder);

        Order result = orderService.placeOrder(newOrderRequest);

        // 3. Verify: save was called once
        verify(orderRepository, times(1)).save(any(Order.class));

        // 4. Assert: Quantity is merged (5 + 3 = 8)
        assertEquals(8, result.getQuantity());
        assertEquals(existingPendingOrder.getId(), result.getId());
        assertEquals("PENDING", result.getStatus());
        
        // 5. Assert: Timestamp was updated (the new timestamp should be after the old one)
        assertTrue(result.getOrderDate().isAfter(Instant.now().minusSeconds(1)));
    }

    // --- R: getOrderById Tests ---

    @Test
    void getOrderById_shouldReturnOrder_whenIdExists() {
        // Mock: findById returns the existing order
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existingPendingOrder));

        Order result = orderService.getOrderById(1L);

        // Assert
        assertEquals(1L, result.getId());
        assertEquals(TEST_PRODUCT_ID, result.getProductId());
    }

    @Test
    void getOrderById_shouldThrowOrderNotFoundException_whenIdDoesNotExist() {
        // Mock: findById returns empty
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        // Assert Exception
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById(99L);
        });
    }

    // --- R: getAllOrders Test ---
    
    @Test
    void getAllOrders_shouldReturnAllOrders() {
        // Mock: count is not zero, findAll returns a list
        when(orderRepository.count()).thenReturn(1L);
        List<Order> mockList = Arrays.asList(existingPendingOrder);
        when(orderRepository.findAll()).thenReturn(mockList);

        List<Order> result = orderService.getAllOrders();

        // Verify: Sample data was NOT inserted
        verify(orderRepository, never()).save(any(Order.class));
        
        // Assert
        assertEquals(1, result.size());
    }
    
    // --- U: cancelOrder Tests ---

    @Test
    void cancelOrder_shouldChangeStatusToCancelled_whenStatusIsPENDING() {
        // 1. Mock: findById returns the existing PENDING order
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existingPendingOrder));
        
        // 2. Mock: when save is called, update the status on the returned order
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            assertEquals("CANCELLED", order.getStatus()); // Check status before saving
            return order;
        });

        Order result = orderService.cancelOrder(1L);

        // 3. Verify and Assert
        verify(orderRepository, times(1)).save(any(Order.class));
        assertEquals("CANCELLED", result.getStatus());
    }
    
    @Test
    void cancelOrder_shouldNotChangeStatus_whenStatusIsNotPENDING() {
        // Change existing order status for test
        existingPendingOrder.setStatus("SHIPPED");
        
        // 1. Mock: findById returns the existing SHIPPED order
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existingPendingOrder));
        
        // 2. Call the method
        Order result = orderService.cancelOrder(1L);
        
        // 3. Verify and Assert
        verify(orderRepository, never()).save(any(Order.class)); // Should not save
        assertEquals("SHIPPED", result.getStatus()); // Status remains the same
    }

    // --- D: deleteOrder Tests ---

    @Test
    void deleteOrder_shouldSucceed_whenIdExists() {
        // 1. Mock: findById returns the existing order (for getOrderById check)
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existingPendingOrder));

        // 2. Call the delete method
        orderService.deleteOrder(1L);

        // 3. Verify: delete was called exactly once
        verify(orderRepository, times(1)).delete(existingPendingOrder);
    }

    @Test
    void deleteOrder_shouldThrowException_whenIdDoesNotExist() {
        // 1. Mock: findById returns empty (for getOrderById check)
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        // 2. Assert Exception
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.deleteOrder(99L);
        });

        // 3. Verify: delete was NEVER called
        verify(orderRepository, never()).delete(any(Order.class));
    }
}
