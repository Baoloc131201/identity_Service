package com.example.identityService.repository;

import com.example.identityService.entity.PasswordResetToken;
import com.example.identityService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByUserId(String userId);
    Optional<PasswordResetToken> findByUser(User user);
    void deleteByUser(User user);
    Optional<PasswordResetToken> findByToken(String token);
}
