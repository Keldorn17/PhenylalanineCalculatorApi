package com.keldorn.phenylalaninecalculatorapi.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;
import java.util.UUID;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class SecurityCacheConfig {

    private final KeycloakProperties keycloakProperties;

    @Bean("tokenDenylistCache")
    public Cache<UUID, Boolean> tokenDenylistCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(keycloakProperties.getDenylistTtl())
                .maximumSize(50_000)
                .build();
    }

    @Bean("provisionedUsersCache")
    public Cache<UUID, Boolean> provisionedUsersCache() {
        return Caffeine.newBuilder()
                .expireAfterAccess(Duration.ofHours(1))
                .maximumSize(50_000)
                .build();
    }

}
