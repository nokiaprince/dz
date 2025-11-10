package com.example.newsapi.controller;

import com.example.newsapi.model.News;
import com.example.newsapi.model.Category;
import com.example.newsapi.repository.NewsRepository;
import com.example.newsapi.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/news")
public class NewsController {
    private final NewsRepository newsRepository;
    private final CategoryRepository categoryRepository;
    
    public NewsController(NewsRepository newsRepository, CategoryRepository categoryRepository) {
        this.newsRepository = newsRepository;
        this.categoryRepository = categoryRepository;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<News> news = newsRepository.findById(id);
        if (news.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Новость с id " + id + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(news.get());
    }
    
    @GetMapping
    public List<News> getAll() {
        return newsRepository.findAll();
    }
    
    @GetMapping("/category/{categoryId}")
    public List<News> getByCategory(@PathVariable Long categoryId) {
        return newsRepository.findByCategoryId(categoryId);
    }
    
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> request) {
        String title = (String) request.get("title");
        String text = (String) request.get("text");
        String categoryTitle = (String) request.get("category");
        
        // Находим или создаем категорию
        Category category = categoryRepository.findAll().stream()
            .filter(c -> c.getTitle().equals(categoryTitle))
            .findFirst()
            .orElseGet(() -> {
                Category newCategory = new Category();
                newCategory.setTitle(categoryTitle);
                return categoryRepository.save(newCategory);
            });
        
        News news = new News();
        news.setTitle(title);
        news.setText(text);
        news.setDate(Instant.now());
        news.setCategory(category);
        
        News savedNews = newsRepository.save(news);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedNews);
    }
    
    @PutMapping
    public ResponseEntity<?> update(@RequestBody Map<String, Object> request) {
        Long id = Long.valueOf(request.get("id").toString());
        String title = (String) request.get("title");
        String text = (String) request.get("text");
        String categoryTitle = (String) request.get("category");
        
        Optional<News> existingNews = newsRepository.findById(id);
        if (existingNews.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Новость с id " + id + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        
        // Находим или создаем категорию
        Category category = categoryRepository.findAll().stream()
            .filter(c -> c.getTitle().equals(categoryTitle))
            .findFirst()
            .orElseGet(() -> {
                Category newCategory = new Category();
                newCategory.setTitle(categoryTitle);
                return categoryRepository.save(newCategory);
            });
        
        News news = existingNews.get();
        news.setTitle(title);
        news.setText(text);
        news.setDate(Instant.now());
        news.setCategory(category);
        
        News updatedNews = newsRepository.save(news);
        return ResponseEntity.ok(updatedNews);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        if (!newsRepository.existsById(id)) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Новость с id " + id + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        newsRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}