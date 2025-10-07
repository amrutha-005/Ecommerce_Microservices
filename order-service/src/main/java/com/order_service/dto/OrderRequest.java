package com.order_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
//Use explicit constructors if Lombok is failing, as before
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class OrderRequest {
	 private String productId;
	 private int quantity;
	 private BigDecimal price;
	 public String getProductId() {
		 return productId;
	 }
	 public void setProductId(String productId) {
		 this.productId = productId;
	 }
	 public int getQuantity() {
		 return quantity;
	 }
	 public void setQuantity(int quantity) {
		 this.quantity = quantity;
	 }
	 public BigDecimal getPrice() {
		 return price;
	 }
	 public void setPrice(BigDecimal price) {
		 this.price = price;
	 }
	 
	 
}
