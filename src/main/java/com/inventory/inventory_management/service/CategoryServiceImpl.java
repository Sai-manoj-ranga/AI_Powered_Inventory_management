package com.inventory.inventory_management.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.inventory.inventory_management.entity.Category;
import com.inventory.inventory_management.repository.CategoryRepository;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    // Constructor injection
    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // 1. Get all categories
    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // 2. Get category by ID
    @Override
    public Category getCategoryById(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found with ID: " + id));
    }

    // 3. Add a new category
    @Override
    public Category addCategory(Category category) {
        return categoryRepository.save(category);
    }

    // 4. Update complete category
    @Override
    public Category updateCategory(Integer id, Category category) {

        Category existingCategory = getCategoryById(id);
        existingCategory.setCategoryName(category.getCategoryName());
        existingCategory.setDescription(category.getDescription());
        existingCategory.setStatus(category.getStatus());

        return categoryRepository.save(existingCategory);
    }

    // 5. Update only category status
    @Override
    public Category updateCategoryStatus(Integer id, Boolean status) {

        Category existingCategory = getCategoryById(id);

        existingCategory.setStatus(status);

        return categoryRepository.save(existingCategory);
    }

    // 6. Delete (soft delete) category
    @Override
    public void deleteCategory(Integer id) {

        Category existingCategory = getCategoryById(id);

        existingCategory.setStatus(false);

        categoryRepository.save(existingCategory);
    }
}