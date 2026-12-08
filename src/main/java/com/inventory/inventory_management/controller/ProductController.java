
package com.inventory.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inventory.inventory_management.dto.ProductRequest;
import com.inventory.inventory_management.dto.ProductResponse;
import com.inventory.inventory_management.dto.ProductStatusRequest;
import com.inventory.inventory_management.dto.ProductStockRequest;
import com.inventory.inventory_management.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get all active products
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        List<ProductResponse> products =
                productService.getAllProducts();

        return ResponseEntity.ok(products);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Integer id) {

        ProductResponse product =
                productService.getProductById(id);

        return ResponseEntity.ok(product);
    }

    // Add new product
    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(
            @RequestBody ProductRequest request) {

        ProductResponse savedProduct =
                productService.addProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    // Update product details
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Integer id,
            @RequestBody ProductRequest request) {

        ProductResponse updatedProduct =
                productService.updateProduct(id, request);

        return ResponseEntity.ok(updatedProduct);
    }

    // Update product status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateProductStatus(
            @PathVariable Integer id,
            @RequestBody ProductStatusRequest request) {

        if (request == null || request.getStatus() == null) {
            return ResponseEntity.badRequest().build();
        }

        ProductResponse updatedProduct =
                productService.updateProductStatus(
                        id, request.getStatus());

        return ResponseEntity.ok(updatedProduct);
    }

    // Update product stock
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> updateProductStock(
            @PathVariable Integer id,
            @RequestBody ProductStockRequest request) {

        if (request == null || request.getCurrentStock() == null) {
            return ResponseEntity.badRequest().build();
        }

        ProductResponse updatedProduct =
                productService.updateProductStock(
                        id, request.getCurrentStock());

        return ResponseEntity.ok(updatedProduct);
    }

    // Soft delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Integer id) {

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                "Product deactivated successfully");
    }

    // Get products by category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(
            @PathVariable Integer categoryId) {

        List<ProductResponse> products =
                productService.getProductsByCategory(categoryId);

        return ResponseEntity.ok(products);
    }

    // Get low-stock products
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStockProducts() {

        List<ProductResponse> products =
                productService.getLowStockProducts();

        return ResponseEntity.ok(products);
    }
}
