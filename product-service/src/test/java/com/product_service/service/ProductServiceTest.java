package com.product_service.service;

import com.product_service.dto.ProductRequest;
import com.product_service.exception.ProductNotFoundException;
import com.product_service.model.Product;
import com.product_service.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// 1. Setup Mockito environment
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    // 2. Mock the dependencies (the Repository)
    @Mock
    private ProductRepository productRepository;

    // 3. Inject the mocks into the actual service instance
    @InjectMocks
    private ProductService productService;

    // Mock data for use in tests
    private Product mockProduct;
    private ProductRequest mockProductRequest;

    @BeforeEach
    void setUp() {
        // We use the no-args constructor and setters (guaranteed by @NoArgsConstructor and @Data)
        // to avoid any issues with the @Builder or @AllArgsConstructor setup.
        mockProduct = new Product();
        mockProduct.setId(1L);
        mockProduct.setName("Test Monitor");
        mockProduct.setDescription("Test Description");
        mockProduct.setPrice(new BigDecimal("399.99"));
        mockProduct.setStockQuantity(10);
        

        // Initialize a DTO object
        mockProductRequest = new ProductRequest(
                "Test Monitor",
                "Test Description",
                new BigDecimal("399.99"),
                10
        );
    }

    // --- C: Create Test ---
    @Test
    void createProduct_shouldSaveAndReturnProductRequest() {
        // Define repository behavior: when save() is called, return the mockProduct
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        ProductRequest result = productService.createProduct(mockProductRequest);

        // Verify the repository was called once with any Product object
        verify(productRepository, times(1)).save(any(Product.class));

        // Assert that the returned DTO contains the correct data
        assertEquals("Test Monitor", result.getName());
    }

    // --- R: Read All Test ---
    @Test
    void getAllProducts_shouldReturnListOfProductRequests() {
        // Define repository behavior: return a list containing mockProduct
        List<Product> products = Arrays.asList(mockProduct);
        when(productRepository.findAll()).thenReturn(products);

        List<ProductRequest> results = productService.getAllProducts();

        // Verify findAll was called
        verify(productRepository, times(1)).findAll();

        // Assert the list size and content
        assertEquals(1, results.size());
        assertEquals("Test Monitor", results.get(0).getName());
    }

    // --- R: Read By ID Test (Success) ---
    @Test
    void getProductById_shouldReturnProductRequest_whenIdExists() {
        // Define repository behavior: return the mockProduct wrapped in Optional
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));

        ProductRequest result = productService.getProductById(1L);

        // Assert the returned DTO's name
        assertEquals("Test Monitor", result.getName());
    }

    // --- R: Read By ID Test (Failure) ---
    @Test
    void getProductById_shouldThrowProductNotFoundException_whenIdDoesNotExist() {
        // Define repository behavior: return empty Optional
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Assert that calling the method throws the expected exception
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductById(99L);
        });
    }

    // --- U: Update Test ---
    @Test
    void updateProduct_shouldUpdateAndReturnProductRequest() {
        ProductRequest updateRequest = new ProductRequest(
                "Updated Name",
                "Updated Description",
                new BigDecimal("450.00"),
                5
        );

        // 1. Mock findById to return the existing product
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        // 2. Mock save to return the updated product
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        ProductRequest result = productService.updateProduct(1L, updateRequest);

        // Assert that the returned DTO reflects the update
        assertEquals("Updated Name", result.getName());
        assertEquals(new BigDecimal("450.00"), result.getPrice());

        // Verify the product was saved
        verify(productRepository, times(1)).save(mockProduct);
    }

    // --- D: Delete Test (Success) ---
    @Test
    void deleteProduct_shouldSucceed_whenIdExists() {
        // Mock findById to ensure product exists before deletion
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));

        // Call the delete method
        productService.deleteProduct(1L);

        // Verify that findById and deleteById were both called exactly once
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }

    // --- D: Delete Test (Failure) ---
    @Test
    void deleteProduct_shouldThrowException_whenIdDoesNotExist() {
        // Mock findById to return empty optional
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Assert that calling the method throws the expected exception
        assertThrows(ProductNotFoundException.class, () -> {
            productService.deleteProduct(99L);
        });

        // Verify that deleteById was NEVER called
        verify(productRepository, never()).deleteById(anyLong());
    }
}
