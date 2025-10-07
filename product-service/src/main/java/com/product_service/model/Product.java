package com.product_service.model;

import java.math.BigDecimal;

import jakarta.persistence.*; // Import all necessary JPA annotations
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table(name = "products") 
@Data
// It's highly recommended to uncomment these if you are using Lombok
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Product {
	 
	// 1. Use the JPA @Id
	@jakarta.persistence.Id 
	// 2. Add the generation strategy for MySQL (BIGINT AUTO_INCREMENT)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	// 3. Change ID type to Long (matches BIGINT in MySQL)
	private Long id; 
	
	private String name;
	private String description;
	//private String sku;
	
	// 4. Use DECIMAL(10, 2) in SQL, mapped using @Column(precision, scale)
	@Column(precision = 10, scale = 2, nullable = false)
	private BigDecimal price; 
	
	private Integer stockQuantity;
	
	// --- Getter/Setter Methods ---
    // If you uncomment @Data, you can delete all methods below, as Lombok generates them.
	 public Long getId() { // Return type is now Long
		 return id;
	 }
	 public void setId(Long id) { // Parameter type is now Long
		 this.id = id;
	 }
	 public String getName() {
		 return name;
	 }
	 public void setName(String name) {
		 this.name = name;
	 }
	 public String getDescription() {
		 return description;
	 }
	 public void setDescription(String description) {
		 this.description = description;
	 }
	 public BigDecimal getPrice() { // Use Double for consistency if using Double in field
		 return price;
	 }
	 public void setPrice(BigDecimal price) { // Use Double
		 this.price = price;
	 }
	 public Integer getStockQuantity() { // Use Integer for consistency if using Integer in field
		 return stockQuantity;
	 }
	 public void setStockQuantity(Integer stockQuantity) { // Use Integer
		 this.stockQuantity = stockQuantity;
	 }
	  
}