package com.example.identityService.service.Impl;

import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.response.ForgotPasswordResponse;
import com.example.identityService.dto.response.ResetPasswordResponse;
import com.example.identityService.entity.PasswordResetToken;
import com.example.identityService.entity.User;
import com.example.identityService.exception.AppException;
import com.example.identityService.repository.PasswordResetTokenRepository;
import com.example.identityService.repository.UserRepository;
import com.example.identityService.service.IAuthenticationService;
import com.example.identityService.service.IForgotPasswordService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class ForgotPasswordService implements IForgotPasswordService {
    private final UserRepository userRepository;
    private final IAuthenticationService authenticationService;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.reset-password.ttl-minutes:15}")
    private long ttlMinutes;

    @Value("${app.reset-password.base-url:http://localhost:8080}")
    private String baseUrl;

    public ForgotPasswordService(UserRepository userRepository, IAuthenticationService authenticationService, PasswordResetTokenRepository tokenRepository, EmailService emailService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public ForgotPasswordResponse processRequestForgotPassword(String email) {
        try {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        String newToken = authenticationService.generateToken(user);

        PasswordResetToken resetToken = tokenRepository.findByUser(user)
                .orElseGet(PasswordResetToken::new);

        resetToken.setToken(newToken);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(ttlMinutes));

        tokenRepository.save(resetToken);

        String resetLink = baseUrl + "/reset-password?token=" + newToken;

            emailService.send(
                     user.getEmail(),
                    "Password Reset Request",
                    "Click here to reset your password: " + resetLink
            );
        }
        catch (MailException e) {
            log.error("Failed to send password reset email for {}", email, e);
            throw new RuntimeException("Unable to send reset email");

        } catch (JwtException e) {
            log.error("Failed to generate reset token for {}", email, e);
            throw new RuntimeException("Unable to generate reset token");

        } catch (Exception e) {
            log.error("Unexpected error during password reset request for {}", email, e);
            throw new RuntimeException("Password reset request failed");
        }

        return ForgotPasswordResponse.builder().message("Send email forgot password successfully").build();
    }

    @Override
    public ResetPasswordResponse processRequestResetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> verifyToken = tokenRepository.findByToken(token.trim());
        if(verifyToken.isEmpty()){
            throw new AppException(ErrorCode.TOKEN_NOT_EXIST);
        }
        if(verifyToken.get().isUsed()){
            throw new IllegalArgumentException("Token is used");
        }
        else if(verifyToken.get().isExpired()){
            throw new IllegalArgumentException("Token is Expired");
        }
        PasswordResetToken objectReset = verifyToken.get();
        User user = objectReset.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        objectReset.setUsedAt(LocalDateTime.now());
        tokenRepository.save(objectReset);
        return ResetPasswordResponse.builder().message("Reset password has successfully").build();
    }
}
