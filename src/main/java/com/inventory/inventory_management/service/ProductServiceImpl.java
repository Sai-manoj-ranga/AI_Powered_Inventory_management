
package com.inventory.inventory_management.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.inventory.inventory_management.dto.ProductRequest;
import com.inventory.inventory_management.dto.ProductResponse;
import com.inventory.inventory_management.entity.Category;
import com.inventory.inventory_management.entity.Product;
import com.inventory.inventory_management.repository.CategoryRepository;
import com.inventory.inventory_management.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get all active products
    @Override
    public List<ProductResponse> getAllProducts() {

        return productRepository.findByStatusTrue()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get product by ID
    @Override
    public ProductResponse getProductById(Integer id) {

        Product product = findProductById(id);

        return convertToResponse(product);
    }

    // Add a new product
    @Override
    public ProductResponse addProduct(ProductRequest request) {

        validateProductRequest(request);

        // Check whether SKU already exists
        if (productRepository.existsBySku(request.getSku().trim())) {
            throw new IllegalArgumentException(
                    "Product already exists with SKU: " + request.getSku());
        }

        // Check category
        Category category = getActiveCategory(request.getCategoryId());

        Product product = new Product();

        product.setCategory(category);
        product.setProductName(request.getProductName().trim());
        product.setSku(request.getSku().trim());
        product.setDescription(request.getDescription());
        product.setPurchasePrice(request.getPurchasePrice());
        product.setSellingPrice(request.getSellingPrice());

        product.setCurrentStock(
                request.getCurrentStock() != null
                        ? request.getCurrentStock() : 0);

        product.setReorderLevel(
                request.getReorderLevel() != null
                        ? request.getReorderLevel() : 10);

        product.setUnit(
                request.getUnit() != null && !request.getUnit().isBlank()
                        ? request.getUnit().trim() : "Piece");

        product.setStatus(
                request.getStatus() != null
                        ? request.getStatus() : true);

        Product savedProduct = productRepository.save(product);

        return convertToResponse(savedProduct);
    }

    // Update existing product details
    @Override
    public ProductResponse updateProduct(
            Integer id, ProductRequest request) {

        validateProductRequest(request);

        Product existingProduct = findProductById(id);

        // Check whether the new SKU belongs to another product
        Product skuProduct = productRepository.findBySku(
                request.getSku().trim());

        if (skuProduct != null
                && !skuProduct.getProductId().equals(id)) {

            throw new IllegalArgumentException(
                    "SKU already exists: " + request.getSku());
        }

        Category category = getActiveCategory(request.getCategoryId());

        existingProduct.setCategory(category);
        existingProduct.setProductName(request.getProductName().trim());
        existingProduct.setSku(request.getSku().trim());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPurchasePrice(request.getPurchasePrice());
        existingProduct.setSellingPrice(request.getSellingPrice());

        existingProduct.setCurrentStock(
                request.getCurrentStock() != null
                        ? request.getCurrentStock() : 0);

        existingProduct.setReorderLevel(
                request.getReorderLevel() != null
                        ? request.getReorderLevel() : 10);

        existingProduct.setUnit(
                request.getUnit() != null && !request.getUnit().isBlank()
                        ? request.getUnit().trim() : "Piece");

        if (request.getStatus() != null) {
            existingProduct.setStatus(request.getStatus());
        }

        Product updatedProduct = productRepository.save(existingProduct);

        return convertToResponse(updatedProduct);
    }

    // Update product status
    @Override
    public ProductResponse updateProductStatus(
            Integer id, Boolean status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Product status cannot be empty");
        }

        Product product = findProductById(id);

        product.setStatus(status);

        Product updatedProduct = productRepository.save(product);

        return convertToResponse(updatedProduct);
    }

    // Update product stock
    @Override
    public ProductResponse updateProductStock(
            Integer id, Integer currentStock) {

        if (currentStock == null || currentStock < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be null or negative");
        }

        Product product = findProductById(id);

        product.setCurrentStock(currentStock);

        Product updatedProduct = productRepository.save(product);

        return convertToResponse(updatedProduct);
    }

    // Delete product (soft delete)
    @Override
    public void deleteProduct(Integer id) {

        Product product = findProductById(id);

        product.setStatus(false);

        productRepository.save(product);
    }

    // Get products by category
    @Override
    public List<ProductResponse> getProductsByCategory(
            Integer categoryId) {

        getActiveCategory(categoryId);

        return productRepository
                .findByCategory_CategoryIdAndStatusTrue(categoryId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get products with low stock
    @Override
    public List<ProductResponse> getLowStockProducts() {

        return productRepository.findByStatusTrue()
                .stream()
                .filter(product ->
                        product.getCurrentStock() != null
                        && product.getReorderLevel() != null
                        && product.getCurrentStock()
                                <= product.getReorderLevel())
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Find product by ID
    private Product findProductById(Integer id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Product ID cannot be null");
        }

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found with ID: " + id));
    }

    // Find and validate category
    private Category getActiveCategory(Integer categoryId) {

        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Category ID cannot be null");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Category not found with ID: " + categoryId));

        if (Boolean.FALSE.equals(category.getStatus())) {
            throw new IllegalStateException(
                    "Cannot assign an inactive category to a product");
        }

        return category;
    }

    // Validate product request
    private void validateProductRequest(ProductRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Product request cannot be empty");
        }

        if (request.getProductName() == null
                || request.getProductName().isBlank()) {
            throw new IllegalArgumentException(
                    "Product name is required");
        }

        if (request.getSku() == null
                || request.getSku().isBlank()) {
            throw new IllegalArgumentException(
                    "Product SKU is required");
        }

        if (request.getPurchasePrice() == null
                || request.getPurchasePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Purchase price cannot be null or negative");
        }

        if (request.getSellingPrice() == null
                || request.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Selling price cannot be null or negative");
        }

        if (request.getCurrentStock() != null
                && request.getCurrentStock() < 0) {
            throw new IllegalArgumentException(
                    "Current stock cannot be negative");
        }

        if (request.getReorderLevel() != null
                && request.getReorderLevel() < 0) {
            throw new IllegalArgumentException(
                    "Reorder level cannot be negative");
        }
    }

    // Convert Product entity into ProductResponse DTO
    private ProductResponse convertToResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setProductId(product.getProductId());

        response.setCategoryId(
                product.getCategory().getCategoryId());

        response.setCategoryName(
                product.getCategory().getCategoryName());

        response.setProductName(product.getProductName());
        response.setSku(product.getSku());
        response.setDescription(product.getDescription());
        response.setPurchasePrice(product.getPurchasePrice());
        response.setSellingPrice(product.getSellingPrice());
        response.setCurrentStock(product.getCurrentStock());
        response.setReorderLevel(product.getReorderLevel());
        response.setUnit(product.getUnit());
        response.setStatus(product.getStatus());
        response.setCreatedAt(product.getCreatedAt());

        return response;
    }
}
