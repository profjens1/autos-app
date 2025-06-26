package com.example.autos.repository;

import com.example.autos.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // falls du nach Username o. Ä. suchen willst:
    boolean existsByUsername(String username);
    Optional<User>  findByUsername(String username);
}