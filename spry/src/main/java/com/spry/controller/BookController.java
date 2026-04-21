package com.spry.controller;

import java.util.List;

import com.spry.entity.Book;
import com.spry.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<Book>> getAll(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer publishedYear) {
        log.info("GET /api/books - Fetching books with filters - author: {}, publishedYear: {}", author, publishedYear);
        return ResponseEntity.ok(bookService.findAll(author, publishedYear));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        log.info("GET /api/books/{} - Fetching book by id", id);
        return bookService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Book>> searchByTitle(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/books/search - title: {}, author: {}, page: {}, size: {}", title, author, page, size);
        Page<Book> books = bookService.searchByTitle(title, author, PageRequest.of(page, size));
        return ResponseEntity.ok(books);
    }

    @PostMapping
    public ResponseEntity<Book> create(@RequestBody Book book) {
        log.info("POST /api/books - Creating book: {}", book.getTitle());
        Book saved = bookService.save(book);
        log.info("Book created with id: {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable Long id, @RequestBody Book book) {
        log.info("PUT /api/books/{} - Updating book", id);
        Book updated = bookService.update(id, book);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/books/{} - Soft deleting book", id);
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
