package com.spry.repository;

import java.util.List;
import java.util.Optional;

import com.spry.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByName(String name);

    List<User> findByWishBookId(Long wishBookId);
}
