package com.example.newsapi.controller;

import com.example.newsapi.model.Category;
import com.example.newsapi.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryRepository categoryRepository;
    
    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        if (category.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Категория с id " + id + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(category.get());
    }
    
    @GetMapping
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }
    
    @PostMapping
    public ResponseEntity<Category> create(@RequestBody Category category) {
        Category savedCategory = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
    }
    
    @PutMapping
    public ResponseEntity<?> update(@RequestBody Category category) {
        if (!categoryRepository.existsById(category.getId())) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Категория с id " + category.getId() + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        Category updatedCategory = categoryRepository.save(category);
        return ResponseEntity.ok(updatedCategory);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Категория с id " + id + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}