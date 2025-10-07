package com.order_service.model;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id; 
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;



@Entity
@Table(name = "orders")
public class Order {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id; // Primary Key must be Long/Integer for auto-increment

	    @Column(name = "product_id", nullable = false)
	    private String productId;
	    
	    @Column(name = "quantity", nullable = false)
	    private Integer quantity; 

	    @Column(name = "price", nullable = false, precision = 19, scale = 4)
	    private BigDecimal price; 
	    
	    @Column(name = "status")
	    private String status; 
	    
	    @Column(name = "order_date")
	    private Instant orderDate;
		public Long getId() {
			return id;
		}
		
		// JPA requires a no-arg constructor
	    public Order() {}
		public void setId(Long id) {
			this.id = id;
		}
		public String getProductId() {
			return productId;
		}
		public void setProductId(String productId) {
			this.productId = productId;
		}
		public Integer getQuantity() {
			return quantity;
		}
		public void setQuantity(Integer quantity) {
			this.quantity = quantity;
		}
		public BigDecimal getPrice() {
			return price;
		}
		public void setPrice(BigDecimal price) {
			this.price = price;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public Instant getOrderDate() {
			return orderDate;
		}
		public void setOrderDate(Instant orderDate) {
			this.orderDate = orderDate;
		}
	    
}
