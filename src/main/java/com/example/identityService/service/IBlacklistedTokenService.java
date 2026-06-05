package com.example.identityService.service;

import java.util.Date;

public interface IBlacklistedTokenService {
    void blacklist(String jti, Date expiredTime);
    boolean isBlacklisted(String jti);
}
