package com.spry.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import com.spry.entity.Book;
import com.spry.entity.User;
import com.spry.exception.ValidationException;
import com.spry.repository.BookRepository;
import com.spry.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public List<User> findAll() {
        log.info("Fetching all users");
        List<User> users = userRepository.findAll();
        log.info("Found {} users", users.size());
        return users;
    }

    public Optional<User> findByName(String name) {
        log.info("Fetching user by name: {}", name);
        Optional<User> user = userRepository.findByName(name);
        log.info("User found: {}", user.isPresent());
        return user;
    }

    @Transactional
    public User save(User user) {
        log.info("Saving new user: {}", user.getName());
        User saved = userRepository.save(user);
        log.info("User saved with id: {}", saved.getId());
        return saved;
    }

    @Transactional
    public User update(Long id, User updated) {
        log.info("Updating user with id: {}", id);
        return userRepository.findById(id)
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setBookId(updated.getBookId());
                    User saved = userRepository.save(existing);
                    log.info("User updated successfully: {}", id);
                    return saved;
                })
                .orElseThrow(() -> {
                    log.error("User not found with id: {}", id);
                    return new RuntimeException("User not found with id: " + id);
                });
    }

    @Transactional
    public void deleteById(Long id) {
        log.info("Deleting user with id: {}", id);
        userRepository.deleteById(id);
        log.info("User deleted: {}", id);
    }

    public void returnBook(Long userId, Long bookId) {
        log.info("Return book request - userId: {}, bookId: {}", userId, bookId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id: {}", userId);
                    return new ValidationException("User not found with id: " + userId);
                });

        if (!Objects.equals(user.getBookId(), bookId)) {
            log.error("User {} does not have book {}. User's current bookId: {}", userId, bookId, user.getBookId());
            throw new ValidationException("User " + userId + " does not have book " + bookId);
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            log.info("Thread executor started - processing return book for userId: {}, bookId: {}", userId, bookId);
            try {
                processReturnBook(user, userId, bookId);
                updateWishlist(bookId);

                log.info("Return book completed successfully - userId: {}, bookId: {}", userId, bookId);
            } catch (Exception e) {
                log.error("Error processing return book - userId: {}, bookId: {}, error: {}", userId, bookId, e.getMessage());
            }
        });
        executor.shutdown();
    }

    @Transactional
    public void processReturnBook(User user, Long userId, Long bookId) {
        Book book = bookRepository.findByIdAndDeleted(bookId, 0)
                .orElseThrow(() -> new ValidationException("Book not found with id: " + bookId));

        book.setAvailabilityStatus("AVAILABLE");
        book.setUser(null);
        bookRepository.save(book);
        log.info("Book {} availability status set to AVAILABLE", bookId);

        user.setBookId(null);
        userRepository.save(user);
        log.info("User {} bookId cleared", userId);
    }

    public void updateWishlist(Long bookId) {
        log.info("Updating wishlist for bookId: {}", bookId);
        List<User> wishlistUsers = userRepository.findByWishBookId(bookId);
        if (wishlistUsers.isEmpty()) {
            log.info("No users found in wishlist for bookId: {}", bookId);
            return;
        }
        List<Long> userIds = wishlistUsers.stream()
                .map(User::getId)
                .collect(Collectors.toList());
        log.info("Users in wishlist for bookId {}: {}", bookId, userIds);
    }
}
