package com.example.newsapi.service;

import com.example.newsapi.model.News;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class NewsService {
    private final ConcurrentHashMap<Long, News> newsStorage = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    
    public News getById(Long id) {
        return newsStorage.get(id);
    }
    
    public List<News> getAll() {
        return new ArrayList<>(newsStorage.values());
    }
    
    public News create(News news) {
        Long newId = idCounter.getAndIncrement();
        news.setId(newId);
        if (news.getDate() == null) {
            news.setDate(Instant.now());
        }
        newsStorage.put(newId, news);
        return news;
    }
    
    public News update(News news) {
        if (!newsStorage.containsKey(news.getId())) {
            return null;
        }
        if (news.getDate() == null) {
            news.setDate(Instant.now());
        }
        newsStorage.put(news.getId(), news);
        return news;
    }
    
    public boolean deleteById(Long id) {
        return newsStorage.remove(id) != null;
    }
}