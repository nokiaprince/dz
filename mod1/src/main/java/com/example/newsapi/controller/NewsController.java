package com.example.newsapi.controller;

import com.example.newsapi.model.News;
import com.example.newsapi.service.NewsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
public class NewsController {
    private final NewsService newsService;
    
    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        News news = newsService.getById(id);
        if (news == null) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Новость с ID " + id + " не найдена.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(news);
    }
    
    @GetMapping
    public List<News> getAll() {
        return newsService.getAll();
    }
}

@PostMapping
public ResponseEntity<News> create(@RequestBody News news) {
    News createdNews = newsService.create(news);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdNews);
}

@PutMapping
public ResponseEntity<?> update(@RequestBody News news) {
    News updatedNews = newsService.update(news);
    if (updatedNews == null) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Новость с ID " + news.getId() + " не найдена.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    return ResponseEntity.ok(updatedNews);
}

@DeleteMapping("/{id}")
public ResponseEntity<?> deleteById(@PathVariable Long id) {
    boolean deleted = newsService.deleteById(id);
    if (!deleted) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Новость с ID " + id + " не найдена.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
}