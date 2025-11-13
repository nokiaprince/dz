package com.skillbox.booksredis.service;

import com.skillbox.booksredis.domain.Book;
import com.skillbox.booksredis.domain.Category;
import com.skillbox.booksredis.repository.BookRepository;
import com.skillbox.booksredis.repository.CategoryRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class BookService {

    public static final String CACHE_BOOK_BY_TITLE_AUTHOR = "bookByTitleAuthor";
    public static final String CACHE_BOOKS_BY_CATEGORY = "booksByCategory";

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final CacheManager cacheManager;

    public BookService(BookRepository bookRepository,
                       CategoryRepository categoryRepository,
                       CacheManager cacheManager) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.cacheManager = cacheManager;
    }

    @Cacheable(value = CACHE_BOOK_BY_TITLE_AUTHOR, key = "#title + ':' + #author")
    public Optional<Book> getByTitleAndAuthor(String title, String author) {
        return bookRepository.findByTitleAndAuthor(title, author);
    }

    @Cacheable(value = CACHE_BOOKS_BY_CATEGORY, key = "#categoryName")
    public List<Book> listByCategory(String categoryName) {
        return bookRepository.findAllByCategory_Name(categoryName);
    }

    @Transactional
    public Book create(String title, String author, String categoryName) {
        Category category = categoryRepository.findByName(categoryName)
                .orElseGet(() -> categoryRepository.save(new Category(categoryName)));
        Book saved = bookRepository.save(new Book(title, author, category));
        // targeted cache evictions
        evictByTitleAuthor(title, author);
        evictByCategory(categoryName);
        return saved;
    }

    @Transactional
    public Optional<Book> update(Long id, String title, String author, String categoryName) {
        return bookRepository.findById(id).map(existing -> {
            // compute old keys
            String oldTitle = existing.getTitle();
            String oldAuthor = existing.getAuthor();
            String oldCategory = existing.getCategory().getName();

            // update fields
            existing.setTitle(title);
            existing.setAuthor(author);
            Category category = categoryRepository.findByName(categoryName)
                    .orElseGet(() -> categoryRepository.save(new Category(categoryName)));
            existing.setCategory(category);

            Book saved = bookRepository.save(existing);

            // evict old and new keys
            evictByTitleAuthor(oldTitle, oldAuthor);
            evictByCategory(oldCategory);
            evictByTitleAuthor(title, author);
            evictByCategory(categoryName);

            return saved;
        });
    }

    @Transactional
    public boolean delete(Long id) {
        return bookRepository.findById(id).map(existing -> {
            String title = existing.getTitle();
            String author = existing.getAuthor();
            String categoryName = existing.getCategory().getName();
            bookRepository.delete(existing);
            // evict caches affected by this book
            evictByTitleAuthor(title, author);
            evictByCategory(categoryName);
            return true;
        }).orElse(false);
    }

    private void evictByTitleAuthor(String title, String author) {
        Cache cache = cacheManager.getCache(CACHE_BOOK_BY_TITLE_AUTHOR);
        if (cache != null) {
            cache.evictIfPresent(title + ':' + author);
        }
    }

    private void evictByCategory(String categoryName) {
        Cache cache = cacheManager.getCache(CACHE_BOOKS_BY_CATEGORY);
        if (cache != null) {
            cache.evictIfPresent(categoryName);
        }
    }
}
