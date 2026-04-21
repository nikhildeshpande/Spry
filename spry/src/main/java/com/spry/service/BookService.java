package com.spry.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.spry.entity.Book;
import com.spry.exception.ValidationException;
import com.spry.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public List<Book> findAll(String author, Integer publishedYear) {
        log.info("Fetching books with filters - author: {}, publishedYear: {}", author, publishedYear);
        List<Book> books;
        if (author != null && publishedYear != null) {
            books = bookRepository.findByAuthorAndPublishedYearAndDeleted(author, publishedYear, 0);
        } else if (author != null) {
            books = bookRepository.findByAuthorAndDeleted(author, 0);
        } else if (publishedYear != null) {
            books = bookRepository.findByPublishedYearAndDeleted(publishedYear, 0);
        } else {
            books = bookRepository.findByDeletedEquals(0);
        }
        log.info("Found {} books", books.size());
        return books;
    }

    public Optional<Book> findById(Long id) {
        log.info("Fetching book by id: {}", id);
        Optional<Book> book = bookRepository.findByIdAndDeleted(id, 0);
        log.info("Book found: {}", book.isPresent());
        return book;
    }

    public Page<Book> searchByTitle(String title, String author, Pageable pageable) {
        log.info("Searching books by title: {} author: {} page: {} size: {}", title, author, pageable.getPageNumber(), pageable.getPageSize());
        Page<Book> books;
        if (title != null) {
            books = bookRepository.findByTitleContainingIgnoreCaseAndDeleted(title, 0, pageable);
        } else if (author != null) {
            books = bookRepository.findByAuthorContainingIgnoreCaseAndDeleted(author, 0, pageable);
        } else {
            books = Page.empty(pageable);
        }
        log.info("Found {} books (page {} of {})", books.getNumberOfElements(), books.getNumber(), books.getTotalPages());
        return books;
    }

    @Transactional
    public Book save(Book book) {
        log.info("Saving new book: {}", book.getTitle());
        if (book.getIsbn() != null && bookRepository.existsByIsbnAndDeleted(book.getIsbn(), 0)) {
            log.error("Duplicate ISBN found: {}", book.getIsbn());
            throw new ValidationException("A book with ISBN " + book.getIsbn() + " already exists");
        }
        book.setDeleted(0);
        Book saved = bookRepository.save(book);
        log.info("Book saved with id: {}", saved.getId());
        return saved;
    }

    @Transactional
    public Book update(Long id, Book updated) {
        log.info("Updating book with id: {}", id);
        return bookRepository.findByIdAndDeleted(id, 0)
                .map(existing -> {
                    existing.setTitle(updated.getTitle());
                    existing.setAuthor(updated.getAuthor());
                    existing.setIsbn(updated.getIsbn());
                    existing.setPublishedYear(updated.getPublishedYear());
                    existing.setAvailabilityStatus(updated.getAvailabilityStatus());
                    existing.setUser(updated.getUser());
                    Book saved = bookRepository.save(existing);
                    log.info("Book updated successfully: {}", id);
                    return saved;
                })
                .orElseThrow(() -> {
                    log.error("Book not found with id: {}", id);
                    return new RuntimeException("Book not found with id: " + id);
                });
    }

    @Transactional
    public void deleteById(Long id) {
        log.info("Soft deleting book with id: {}", id);
        bookRepository.findByIdAndDeleted(id, 0)
                .ifPresentOrElse(book -> {
                    book.setDeleted(1);
                    bookRepository.save(book);
                    log.info("Book soft deleted: {}", id);
                }, () -> log.warn("Book not found for soft delete, id: {}", id));
    }
}
