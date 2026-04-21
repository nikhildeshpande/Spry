package com.spry.repository;

import java.util.List;
import java.util.Optional;

import com.spry.entity.Book;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByDeletedEquals(Integer deleted);

    Optional<Book> findByIdAndDeleted(Long id, Integer deleted);

    List<Book> findByTitleContainingIgnoreCaseAndDeleted(String title, Integer deleted);
    List<Book> findByAuthorContainingIgnoreCaseAndDeleted(String author, Integer deleted);

    Page<Book> findByTitleContainingIgnoreCaseAndDeleted(String title, Integer deleted, Pageable pageable);
    Page<Book> findByAuthorContainingIgnoreCaseAndDeleted(String author, Integer deleted, Pageable pageable);

    boolean existsByIsbnAndDeleted(Integer isbn, Integer deleted);

    List<Book> findByAuthorAndDeleted(String author, Integer deleted);

    List<Book> findByPublishedYearAndDeleted(Integer publishedYear, Integer deleted);

    List<Book> findByAuthorAndPublishedYearAndDeleted(String author, Integer publishedYear, Integer deleted);
}
