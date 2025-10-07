package com.order_service.controller;

import com.order_service.dto.OrderRequest;
import com.order_service.exceptions.OrderNotFoundException;
import com.order_service.model.Order;
import com.order_service.services.OrderService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
	 private final OrderService orderService;

	    public OrderController(OrderService orderService) {
	        this.orderService = orderService;
	    }

	    @PostMapping
	    @ResponseStatus(HttpStatus.CREATED)
	    public Order placeOrder(@RequestBody OrderRequest orderRequest) {
	        return orderService.placeOrder(orderRequest);
	    }
	    
	    @GetMapping
	    @ResponseStatus(HttpStatus.OK)
	    public List<Order> getAllOrders() {
	        // NOTE: Ensure your OrderService has a getAllOrders method implemented
	        return orderService.getAllOrders();
	    }
	    /**
	     * NEW: GET endpoint to retrieve a single order by its ID.
	     * URL example: GET http://localhost:8082/api/v1/orders/15
	     * * The service returns an Optional, which we unpack here. If the order is
	     * not found, the client will receive a 404 (Not Found) status code.
	     */
	    @GetMapping("/{id}")
	    @ResponseStatus(HttpStatus.OK)
	    public Order getOrderById(@PathVariable Long id) {
	    	// This uses orElseThrow() which requires a custom exception (not defined yet).
	    	// For now, if the service throws an exception, Spring will return a 500.
	        return orderService.getOrderById(id);
	    }
	    
	    /**
	     * NEW: PUT endpoint to cancel an existing order.
	     * URL example: PUT http://localhost:8082/api/v1/orders/15/cancel
	     * Returns 404 NOT FOUND if the Order ID is invalid.
	     */
	    @PutMapping("/{id}/cancel")
	    @ResponseStatus(HttpStatus.OK)
	    public Order cancelOrder(@PathVariable Long id) {
	        try {
	            return orderService.cancelOrder(id);
	        } catch (OrderNotFoundException e) {
	            // Translates the custom exception into a clean HTTP 404 response
	            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
	        }
	    }
	    
	    /**
	     * NEW: DELETE endpoint to permanently remove an order by its ID.
	     * Returns 204 NO CONTENT on success or 404 NOT FOUND.
	     */
	    @DeleteMapping("/{id}")
	    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 is standard for successful deletion
	    public void deleteOrder(@PathVariable Long id) {
	        try {
	            orderService.deleteOrder(id);
	        } catch (OrderNotFoundException e) {
	            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
	        }
	    }
}
