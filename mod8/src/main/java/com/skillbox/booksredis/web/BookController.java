package com.skillbox.booksredis.web;

import com.skillbox.booksredis.domain.Book;
import com.skillbox.booksredis.service.BookService;
import com.skillbox.booksredis.web.dto.BookRequest;
import com.skillbox.booksredis.web.dto.BookResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping("/find")
    public ResponseEntity<BookResponse> findByTitleAndAuthor(@RequestParam String title,
                                                             @RequestParam String author) {
        Optional<Book> book = service.getByTitleAndAuthor(title, author);
        return book.map(value -> ResponseEntity.ok(toResponse(value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/by-category/{name}")
    public List<BookResponse> listByCategory(@PathVariable("name") String categoryName) {
        return service.listByCategory(categoryName).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest req) {
        Book saved = service.create(req.getTitle(), req.getAuthor(), req.getCategoryName());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody BookRequest req) {
        return service.update(id, req.getTitle(), req.getAuthor(), req.getCategoryName())
                .map(saved -> ResponseEntity.ok(toResponse(saved)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean deleted = service.delete(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getCategory().getName());
    }
}
