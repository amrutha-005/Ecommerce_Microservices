package com.order_service.services;

import org.slf4j.Logger; 
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.order_service.dto.OrderRequest;
import com.order_service.model.Order;
import com.order_service.repository.OrderRepository;
import com.order_service.exceptions.OrderNotFoundException; // ⬅️ CRITICAL IMPORT

import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
	 private final OrderRepository orderRepository;
	 
	 private static final Logger log = LoggerFactory.getLogger(OrderService.class);
	 
	    public OrderService(OrderRepository orderRepository) {
	        this.orderRepository = orderRepository;
	    }

	    /**
	     * Handles the logic for placing a new order (or merging into a PENDING order).
	     */
	    public Order placeOrder(OrderRequest orderRequest) {
	        log.info("Received request to place order for product: {} with quantity: {} at price: {}", 
	                 orderRequest.getProductId(), orderRequest.getQuantity(), orderRequest.getPrice());
	        
	     // 1. Check for an existing PENDING order for this product
	        Optional<Order> existingOrderOptional = orderRepository.findFirstByProductIdAndStatus(
	            orderRequest.getProductId(), "PENDING"
	        );
	        
	        if (existingOrderOptional.isPresent()) {
	            // 2. MERGE: Update the existing order's quantity
	            Order existingOrder = existingOrderOptional.get();
	            int newQuantity = existingOrder.getQuantity() + orderRequest.getQuantity();
	            
	            existingOrder.setQuantity(newQuantity);
	            existingOrder.setOrderDate(Instant.now()); // Update timestamp
	            
	            log.info("Merged order ID {} for product {}. New quantity is {}", 
	                     existingOrder.getId(), existingOrder.getProductId(), newQuantity);
	            
	            return orderRepository.save(existingOrder);
	            
	        }
	        else
	        {
	        Order newOrder = new Order();
	        newOrder.setProductId(orderRequest.getProductId());
	        newOrder.setQuantity(orderRequest.getQuantity());
	        
	        newOrder.setPrice(orderRequest.getPrice()); 
	        
	        newOrder.setStatus("PENDING");
	        newOrder.setOrderDate(Instant.now());
	        
	        return orderRepository.save(newOrder);
	    }
	  }
	  
	  // Existing getAllOrders method...
	  @Transactional
	    public List<Order> getAllOrders() {
	        log.info("Fetching all orders from the database.");

	        // Check if the table is empty and insert sample data for quick testing
	        if (orderRepository.count() == 0) {
	            log.warn("Order table is empty. Inserting a sample order.");
	            
	            Order sampleOrder = new Order();
	            sampleOrder.setProductId("sample-sku-001");
	            sampleOrder.setQuantity(1);
	            sampleOrder.setPrice(new BigDecimal("99.99")); 
	            sampleOrder.setStatus("CONFIRMED");
	            sampleOrder.setOrderDate(Instant.now());
	            
	            orderRepository.save(sampleOrder);
	        }
	        
	        return orderRepository.findAll();
	    }
	    
	    /**
		   * Finds an Order by its unique ID. Throws OrderNotFoundException if not found.
		   */
		  public Order getOrderById(Long id) {
		      log.info("Fetching order with ID: {}", id);
		      
		      // ⬅️ CRITICAL FIX: Throws the custom exception expected by the controller.
		      return orderRepository.findById(id)
		    		  .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id)); 
		  }
		  
		  /**
		   * NEW: Updates the status of an existing order to "CANCELLED".
		   */
		  public Order cancelOrder(Long id) {
			  log.info("Cancelling order with ID: {}", id);
			  
			  // Reuses the exception-throwing method to find the order
			  Order orderToCancel = getOrderById(id); 
			  
			  // Basic check: only allow PENDING orders to be cancelled
			  if ("PENDING".equals(orderToCancel.getStatus())) {
				  orderToCancel.setStatus("CANCELLED");
				  orderToCancel.setOrderDate(Instant.now());
				  return orderRepository.save(orderToCancel);
			  } else {
				  log.warn("Attempted to cancel order {} which is already in status: {}", id, orderToCancel.getStatus());
				  return orderToCancel;
			  }
		} // ⬅️ CRITICAL FIX: This closing brace was missing, causing compilation failure.

		  
		  /**
		   * NEW: Deletes an order by its ID, first verifying its existence.
		   */
		  public void deleteOrder(Long id) {
			  log.info("Deleting order with ID: {}", id);
			  
			  // getOrderById throws OrderNotFoundException if not found.
			  Order orderToDelete = getOrderById(id);
			  
			  // If found (no exception thrown), delete the order.
			  orderRepository.delete(orderToDelete);
			  log.info("Order ID {} successfully deleted.", id);
		  }  
}
