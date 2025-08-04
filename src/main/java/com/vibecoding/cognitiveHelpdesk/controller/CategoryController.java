package com.vibecoding.cognitiveHelpdesk.controller;

import com.vibecoding.cognitiveHelpdesk.entity.Category;
import com.vibecoding.cognitiveHelpdesk.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Get all categories
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return ResponseEntity.ok(categories);
    }

    /**
     * Get category by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        return category.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get category by name
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<Category> getCategoryByName(@PathVariable String name) {
        Optional<Category> category = categoryRepository.findByName(name);
        return category.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get categories by popularity
     */
    @GetMapping("/popular")
    public ResponseEntity<List<Category>> getCategoriesByPopularity() {
        List<Category> categories = categoryRepository.findByPopularity();
        return ResponseEntity.ok(categories);
    }

    /**
     * Search categories by keyword
     */
    @GetMapping("/search")
    public ResponseEntity<List<Category>> searchCategories(@RequestParam String keyword) {
        List<Category> categories = categoryRepository.findByKeyword(keyword);
        return ResponseEntity.ok(categories);
    }

    /**
     * Create new category
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody CreateCategoryRequest request) {
        try {
            if (categoryRepository.existsByName(request.getName())) {
                return ResponseEntity.badRequest().build();
            }

            Category category = new Category(
                    request.getName(),
                    request.getDescription(),
                    request.getColor() != null ? request.getColor() : "#007bff"
            );

            Category savedCategory = categoryRepository.save(category);
            return ResponseEntity.ok(savedCategory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update category
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
        Optional<Category> optionalCategory = categoryRepository.findById(id);
        if (optionalCategory.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Category category = optionalCategory.get();
            
            if (request.getName() != null) {
                if (categoryRepository.existsByName(request.getName()) && 
                    !category.getName().equals(request.getName())) {
                    return ResponseEntity.badRequest().build();
                }
                category.setName(request.getName());
            }
            if (request.getDescription() != null) {
                category.setDescription(request.getDescription());
            }
            if (request.getColor() != null) {
                category.setColor(request.getColor());
            }

            Category updatedCategory = categoryRepository.save(category);
            return ResponseEntity.ok(updatedCategory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Delete category
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        categoryRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Request DTOs
    public static class CreateCategoryRequest {
        private String name;
        private String description;
        private String color;

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
    }

    public static class UpdateCategoryRequest {
        private String name;
        private String description;
        private String color;

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
    }
} 