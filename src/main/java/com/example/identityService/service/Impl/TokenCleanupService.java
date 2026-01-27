package com.example.identityService.service.Impl;

import com.example.identityService.repository.InvalidatedTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupService {

    private final InvalidatedTokenRepository invalidatedTokenRepository;

    @Scheduled(fixedRateString = "${app.token-cleanup.interval-ms:3600000}")
    @Transactional
    public void purgeExpiredTokens() {
        Date now = new Date();
        int deletedCount = invalidatedTokenRepository.deleteExpiredTokens(now);

        if (deletedCount > 0) {
            log.info("Purged {} expired invalidated tokens", deletedCount);
        } else {
            log.debug("No expired invalidated tokens to purge");
        }
    }
}
