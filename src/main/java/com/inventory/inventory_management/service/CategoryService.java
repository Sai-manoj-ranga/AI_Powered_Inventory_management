package com.inventory.inventory_management.service;

import java.util.List;

import com.inventory.inventory_management.entity.Category;

public interface CategoryService {
    // Retrieve all categories
    List<Category> getAllCategories();

    // Retrieve category using ID
    Category getCategoryById(Integer id);

    // Add a new category
    Category addCategory(Category category);

    // Update an existing category
    Category updateCategory(Integer id, Category category);

    // Delete category using ID
    void deleteCategory(Integer id);

	Category updateCategoryStatus(Integer id, Boolean status);

}
