package com.product_service.service;

import com.product_service.dto.ProductRequest;
import com.product_service.model.Product;
import com.product_service.repository.ProductRepository;
import com.product_service.exception.ProductNotFoundException; // CRITICAL IMPORT

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service 
@Transactional // Ensures transactional boundaries for all methods
public class ProductService {
	private final ProductRepository productRepository;
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    // Constructor Injection
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    // Helper method to convert DTO (request) to Model (for database persistence)
    // NOTE: SKU is excluded as per your request
    private Product toProduct(ProductRequest request) 
    {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        return product;
    }

    // Helper method to convert Model to DTO (for response)
    // NOTE: ID and SKU are excluded as per your request
    private ProductRequest toProductRequest(Product product) {
    	return new ProductRequest( // Constructor must match these four fields
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity()
    	);
    }

    //---------------------------------------------------------
    // C - Create
    //---------------------------------------------------------
    public ProductRequest createProduct(ProductRequest request) {
        Product product = toProduct(request);
        Product savedProduct = productRepository.save(product);
        // We log the ID, but do not return it in the DTO
        log.info("Product created with ID: {}", savedProduct.getId()); 
        return toProductRequest(savedProduct);
    }

    //---------------------------------------------------------
    // R - Read
    //---------------------------------------------------------
    /**
     * R: Retrieves a single product by ID. Throws ProductNotFoundException if not found.
     */
    public ProductRequest getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        // We find the product by the database-generated ID
        Optional<Product> product = productRepository.findById(id); 
        
        if (product.isEmpty()) {
            throw new ProductNotFoundException("Product not found with ID: " + id); 
        }
        return toProductRequest(product.get());
    }

    /**
     * R: Retrieves all products.
     */
    public List<ProductRequest> getAllProducts() {
        log.info("Fetching all products.");
        return productRepository.findAll().stream() 
                .map(this::toProductRequest)
                .toList();
    }
    
    //---------------------------------------------------------
    // U - Update
    //---------------------------------------------------------
    /**
     * U: Updates an existing product. Throws ProductNotFoundException if not found.
     */
    public ProductRequest updateProduct(Long id, ProductRequest request) {
        log.info("Updating product with ID: {}", id);
        
        // Find by ID first to ensure existence
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        
        // Update fields from the request DTO (excluding SKU/ID)
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStockQuantity(request.getStockQuantity());
        
        Product updatedProduct = productRepository.save(existingProduct);
        return toProductRequest(updatedProduct);
    }

    //---------------------------------------------------------
    // D - Delete
    //---------------------------------------------------------
    /**
     * D: Deletes a product by ID. Throws ProductNotFoundException if not found.
     */
    public void deleteProduct(Long id) {
        log.info("Attempting to delete product with ID: {}", id);

        // Find by ID first to ensure existence
        productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        
        // If found, delete it.
        productRepository.deleteById(id);
        log.info("Product ID {} successfully deleted.", id);
    }
}