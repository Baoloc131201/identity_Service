package com.example.identityService.service.Impl;

import com.example.identityService.Enum.AccountStatus;
import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.request.AuthenticationRequest;
import com.example.identityService.dto.request.IntrospectRequest;
import com.example.identityService.dto.request.LogoutRequest;
import com.example.identityService.dto.request.RefreshRequest;
import com.example.identityService.dto.response.AuthenticationResponse;
import com.example.identityService.dto.response.IntrospectResponse;
import com.example.identityService.dto.response.LogoutResponse;
import com.example.identityService.entity.User;
import com.example.identityService.exception.AppException;
import com.example.identityService.repository.UserRepository;
import com.example.identityService.service.IAuthenticationService;
import com.example.identityService.service.IBlacklistedTokenService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@Slf4j
public class AuthenticationService implements IAuthenticationService {
    private final UserRepository userRepository;
    private final IBlacklistedTokenService blacklistedTokenService;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MINUTES = 15;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refresh-token-duration}")
    protected long REFRESH_TOKEN_DURATION;

    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(UserRepository userRepository, IBlacklistedTokenService blacklistedTokenService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.blacklistedTokenService = blacklistedTokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest) {
//        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        User user = userRepository.findByUserName(authenticationRequest.getUserName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (isAccountLocked(user)) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }
        boolean authenticate = passwordEncoder.matches(authenticationRequest.getPassword(), user.getPassword());

        if (!authenticate) {
            handleFailedAttempt(user);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        resetFailedAttempts(user);
        var token = generateToken(user);
        var accessTokenId = extractJti(token);
        var refreshToken = generateRefreshToken(user, accessTokenId);

        return AuthenticationResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .authenticated(true)
                .build();
    }

    private boolean isAccountLocked(User user) {
        if (user.getStatus() != AccountStatus.LOCKED) {
            return false;
        }

        LocalDateTime lockUntil = user.getLockUntil();

        if (lockUntil == null) {
            return true;
        }

        if (lockUntil.isAfter(LocalDateTime.now())) {
            return true;
        }

        user.setStatus(AccountStatus.ACTIVE);
        user.setFailedLoginAttempts(0);
        user.setLockUntil(null);
        userRepository.save(user);
        return false;
    }

    private void handleFailedAttempt(User user) {
        int newFailedAttempts = user.getFailedLoginAttempts() == null ? 0 : user.getFailedLoginAttempts();
        user.setFailedLoginAttempts(newFailedAttempts + 1);

        if (newFailedAttempts == MAX_FAILED_ATTEMPTS) {
            user.setStatus(AccountStatus.LOCKED);
            user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
        }

        userRepository.save(user);
    }

    private void resetFailedAttempts(User user) {
        user.setFailedLoginAttempts(0);
        user.setLockUntil(null);
        if (user.getStatus() == AccountStatus.LOCKED) {
            user.setStatus(AccountStatus.ACTIVE);
        }
        userRepository.save(user);
    }

    @Override
    public String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        String accessTokenId = UUID.randomUUID().toString();

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUserName())
                .issuer("identityService.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(accessTokenId)
                .claim("scope", buildScope(user))
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public String generateRefreshToken(User user, String accessTokenId) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUserName())
                .issuer("identityService.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(REFRESH_TOKEN_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("type", "refresh")
                .claim("accessTokenId", accessTokenId)
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create refresh token", e);
            throw new RuntimeException(e);
        }
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");

        if (!CollectionUtils.isEmpty(user.getRole()))
            user.getRole().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions()))
                    role.getPermissions().forEach(permission -> stringJoiner.add(permission.getName()));
            });

        return stringJoiner.toString();
    }

    @Override
    public IntrospectResponse introSpect(IntrospectRequest introspectRequest) throws ParseException, JOSEException {
        var token = introspectRequest.getToken();
        boolean isValid = true;

        try {
           verifyToken(token, false);
        }
        catch (AppException e){
            isValid = false;
        }
            return IntrospectResponse.builder().valid(isValid).build();
    }

    @Override
    public LogoutResponse logout(LogoutRequest request) {
        try {
            var signToken = verifyToken(request.getToken(), false);
            String jit = signToken.getJWTClaimsSet().getJWTID();
            Date expiredTime = signToken.getJWTClaimsSet().getExpirationTime();

            blacklistedTokenService.blacklist(jit, expiredTime);
        } catch (ParseException | JOSEException e) {
            throw new RuntimeException(e);
        }
        return LogoutResponse.builder().message("Logout has successfully").build();
    }

    @Override
    public AuthenticationResponse refreshToken(RefreshRequest refreshRequest) throws ParseException, JOSEException {
        // Verify and invalidate the old refresh token
        var signedRefreshJWT = verifyToken(refreshRequest.getRefreshToken(), true);

        var refreshJit = signedRefreshJWT.getJWTClaimsSet().getJWTID();
        var refreshExpiryTime = signedRefreshJWT.getJWTClaimsSet().getExpirationTime();

        blacklistedTokenService.blacklist(refreshJit, refreshExpiryTime);

        // Invalidate the old access token via the embedded accessTokenId claim
        var accessTokenId = (String) signedRefreshJWT.getJWTClaimsSet().getClaim("accessTokenId");
        if (accessTokenId != null) {
            blacklistedTokenService.blacklist(accessTokenId, refreshExpiryTime);
        }

        // Issue new token pair
        var username = signedRefreshJWT.getJWTClaimsSet().getSubject();

        var user =
                userRepository.findByUserName(username).
                        orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        var token = generateToken(user);
        var newAccessTokenId = extractJti(token);
        var newRefreshToken = generateRefreshToken(user, newAccessTokenId);

        return AuthenticationResponse.builder()
                .token(token)
                .refreshToken(newRefreshToken)
                .authenticated(true)
                .message("Refresh token is successfully")
                .build();
    }

    private String extractJti(String token) {
        try {
            return SignedJWT.parse(token).getJWTClaimsSet().getJWTID();
        } catch (ParseException e) {
            throw new RuntimeException("Failed to extract JTI from token", e);
        }
    }

    private SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        String userName = signedJWT.getJWTClaimsSet().getSubject();

        if (isRefresh) {
            String tokenType = (String) signedJWT.getJWTClaimsSet().getClaim("type");
            if (!"refresh".equals(tokenType)) {
                throw new AppException(ErrorCode.TOKEN_INVALID);
            }
        }

        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();

        if (userRepository.findByUserName(userName).isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_EXISTED);
        }
        var verified = signedJWT.verify(verifier);

        if (!(verified && expiryTime.after(new Date()))) throw new AppException(ErrorCode.UNAUTHENTICATED);

        if (blacklistedTokenService.isBlacklisted(signedJWT.getJWTClaimsSet().getJWTID()))
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        return signedJWT;
    }

}
