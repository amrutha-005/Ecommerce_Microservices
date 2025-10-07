package com.product_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data; // Kept for simplicity

@Data 
public class ProductRequest {
	
    // --- Fields (Only the four required business fields) ---
    
	@NotBlank(message = "Product name is required.")
    private String name;

    @NotBlank(message = "Description is required.")
    private String description;

    @NotNull(message = "Price is required.")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0.")
    private BigDecimal price;

    @NotNull(message = "Stock quantity is required.")
    @Min(value = 0, message = "Stock quantity cannot be negative.")
    private int stockQuantity;

    // ------------------------------------------------------------------
    // Manual Getters and Setters 
    // ------------------------------------------------------------------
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    // ------------------------------------------------------------------
    // Manual Constructors (Must match the four fields for the Service layer)
    // ------------------------------------------------------------------
    
    // All-Arguments Constructor
	public ProductRequest(String name, String description, BigDecimal price, int stockQuantity) {
		this.name = name;
		this.description = description;
		this.price = price;
		this.stockQuantity = stockQuantity;
	}

    // No-Arguments Constructor (Needed for JSON deserialization)
	public ProductRequest() {
	}
}