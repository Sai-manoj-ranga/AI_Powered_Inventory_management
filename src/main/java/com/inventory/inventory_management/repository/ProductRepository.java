package com.inventory.inventory_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventory.inventory_management.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Find products belonging to a particular category
    List<Product> findByCategory_CategoryId(Integer categoryId);

    // Find product using SKU
    Product findBySku(String sku);

    // Check whether SKU already exists
    boolean existsBySku(String sku);

    // Find active products
    List<Product> findByStatusTrue();

    // Find products belonging to a category that are active
    List<Product> findByCategory_CategoryIdAndStatusTrue(Integer categoryId);
}
