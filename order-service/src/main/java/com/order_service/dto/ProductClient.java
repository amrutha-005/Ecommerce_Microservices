package com.order_service.dto;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "productservice", url = "http://localhost:7072")
public interface ProductClient {
	@PutMapping("/products/{id}/decrease")
   ResponseEntity<?> decreaseQuantity(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

}