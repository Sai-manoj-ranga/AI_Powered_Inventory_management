
package com.inventory.inventory_management.service;

import java.util.List;

import com.inventory.inventory_management.dto.ProductRequest;
import com.inventory.inventory_management.dto.ProductResponse;

public interface ProductService {

    // Get all active products
    List<ProductResponse> getAllProducts();

    // Get product by ID
    ProductResponse getProductById(Integer id);

    // Add a new product
    ProductResponse addProduct(ProductRequest request);

    // Update existing product details
    ProductResponse updateProduct(Integer id, ProductRequest request);

    // Update product status
    ProductResponse updateProductStatus(Integer id, Boolean status);

    // Update product stock
    ProductResponse updateProductStock(Integer id, Integer currentStock);

    // Delete product (soft delete)
    void deleteProduct(Integer id);

    // Get products by category
    List<ProductResponse> getProductsByCategory(Integer categoryId);

    // Get products with low stock
    List<ProductResponse> getLowStockProducts();
}
