package com.keldorn.phenylalaninecalculatorapi.service;

import com.github.benmanes.caffeine.cache.Cache;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class TokenDenylistService {

    private final Cache<UUID, Boolean> tokenDenylistCache;

    public TokenDenylistService(@Qualifier("tokenDenylistCache") Cache<UUID, Boolean> tokenDenylistCache) {
        this.tokenDenylistCache = tokenDenylistCache;
    }

    public void revokeToken(UUID userId) {
        if (userId != null) {
            tokenDenylistCache.put(userId, Boolean.TRUE);
        }
    }

    public boolean isRevoked(UUID userId) {
        if (userId == null) {
            return false;
        }
        return tokenDenylistCache.getIfPresent(userId) != null;
    }

}
