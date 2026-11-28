package com.keldorn.phenylalaninecalculatorapi.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.keldorn.phenylalaninecalculatorapi.repository.UserRepository;

import java.util.UUID;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class UserProvisioningService {

    private final UserRepository userRepository;
    private final Cache<UUID, Boolean> provisionedUsersCache;

    public UserProvisioningService(UserRepository userRepository,
            @Qualifier("provisionedUsersCache") Cache<UUID, Boolean> provisionedUsersCache) {
        this.userRepository = userRepository;
        this.provisionedUsersCache = provisionedUsersCache;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ensureProvisioned(UUID userId) {
        if (provisionedUsersCache.getIfPresent(userId) != null) {
            return;
        }
        log.debug("Ensuring local user profile exists for {}", userId);
        userRepository.insertIfNotExists(userId.toString());
        provisionedUsersCache.put(userId, Boolean.TRUE);
    }

    public void evict(UUID userId) {
        if (userId != null) {
            provisionedUsersCache.invalidate(userId);
        }
    }

}
