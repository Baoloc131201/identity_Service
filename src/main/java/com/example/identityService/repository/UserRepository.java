package com.example.identityService.repository;

import com.example.identityService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    User findUserById(String id);
    boolean existsByUserName(String name);
    Optional<User> findByUserName(String name);
}
