
package com.inventory.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inventory.inventory_management.entity.Category;
import com.inventory.inventory_management.dto.CategoryStatusRequest;
import com.inventory.inventory_management.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    // Constructor injection
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 1. Get all categories
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    // 2. Get category by ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(
            @PathVariable Integer id) {

        Category category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }

    // 3. Add a new category
    @PostMapping
    public ResponseEntity<Category> addCategory(
            @RequestBody Category category) {

        Category savedCategory = categoryService.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
    }

    // 4. Update complete category
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable Integer id,
            @RequestBody Category category) {

        Category updatedCategory =
                categoryService.updateCategory(id, category);

        return ResponseEntity.ok(updatedCategory);
    }

    // 5. Update only category status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateCategoryStatus(
            @PathVariable Integer id,
            @RequestBody CategoryStatusRequest request) {

        if (request == null || request.getStatus() == null) {
            return ResponseEntity.badRequest()
                    .body("Status cannot be empty. Provide true or false.");
        }

        Category updatedCategory =
                categoryService.updateCategoryStatus(
                        id, request.getStatus());

        return ResponseEntity.ok(updatedCategory);
    }

    // 6. Delete (soft delete) category
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(
            @PathVariable Integer id) {

        categoryService.deleteCategory(id);
        return ResponseEntity.ok("Category deactivated successfully");
    }
}
