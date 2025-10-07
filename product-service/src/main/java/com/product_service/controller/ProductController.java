package com.product_service.controller;


import com.product_service.service.ProductService;
import com.product_service.dto.ProductRequest;
import com.product_service.exception.ProductNotFoundException; // Import the exception
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
	private final ProductService productService;

    // Dependency Injection: Spring automatically injects the @Service bean
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * C: Endpoint to create a new product.
     * POST http://localhost:8081/api/v1/products
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Returns HTTP 201 on success
    public ProductRequest createProduct(@RequestBody @Valid ProductRequest productRequest) {
        return productService.createProduct(productRequest); 
    }

    /**
     * R: Endpoint to get a product by ID.
     * GET http://localhost:8081/api/v1/products/{id}
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) // Returns HTTP 200 on success
    public ProductRequest getProductById(@PathVariable Long id) {
        // The service layer throws ProductNotFoundException, which maps to a 404
        return productService.getProductById(id);
    }
    
    /**
     * R: Endpoint to get all products.
     * GET http://localhost:8081/api/v1/products
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK) // Returns HTTP 200 on success
    public List<ProductRequest> getAllProducts() {
        return productService.getAllProducts();
    }
    
    // --- CRUD METHODS ---
    
    /**
     * U: Endpoint to update an existing product.
     * PUT http://localhost:8081/api/v1/products/{id}
     */
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductRequest updateProduct(@PathVariable Long id, 
                                        @RequestBody @Valid ProductRequest productRequest) {
        // The service layer handles existence check and throws ProductNotFoundException if needed
        return productService.updateProduct(id, productRequest);
    }

    /**
     * D: Endpoint to delete a product by ID.
     * DELETE http://localhost:8081/api/v1/products/{id}
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 is standard for successful deletion
    public void deleteProduct(@PathVariable Long id) {
        // The service layer handles existence check and throws ProductNotFoundException if needed
        productService.deleteProduct(id);
    }
}
