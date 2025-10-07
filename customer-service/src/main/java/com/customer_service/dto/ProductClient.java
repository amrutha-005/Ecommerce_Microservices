package com.customer_service.dto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
 
 
@FeignClient(name = "productservice", url = "http://localhost:7072")
public interface ProductClient {
 
	@GetMapping("/products")
	ResponseEntity<?> getProducts();
}