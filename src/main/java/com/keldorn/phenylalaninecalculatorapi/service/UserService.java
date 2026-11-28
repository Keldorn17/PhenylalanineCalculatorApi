package com.keldorn.phenylalaninecalculatorapi.service;

import com.keldorn.phenylalaninecalculatorapi.domain.entity.User;
import com.keldorn.phenylalaninecalculatorapi.dto.user.UserRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.user.UserResponse;
import com.keldorn.phenylalaninecalculatorapi.exception.DeletedUserTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.exception.InvalidJwtTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.mapper.UserMapper;
import com.keldorn.phenylalaninecalculatorapi.repository.UserRepository;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private static final String PREFERRED_USERNAME_CLAIM = "preferred_username";
    private static final String EMAIL_CLAIM = "email";

    private final UserRepository userRepository;
    private final TokenDenylistService tokenDenylistService;
    private final KeycloakAdminClient keycloakAdminClient;
    private final UserProvisioningService userProvisioningService;
    private final DeleteUserAssociationsService deleteUserAssociationsService;

    @Transactional(readOnly = true)
    public UserResponse getProfile() {
        Jwt jwt = getCurrentJwt();
        UUID userId = parseUserId(jwt);
        userProvisioningService.ensureProvisioned(userId);
        log.debug("Getting Profile information for: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new DeletedUserTokenReceivedException("Unauthorized"));
        return UserMapper.INSTANCE.toModel(
                user,
                jwt.getClaimAsString(PREFERRED_USERNAME_CLAIM),
                jwt.getClaimAsString(EMAIL_CLAIM)
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal getCurrentUserDailyLimit() {
        UUID currentUserId = getCurrentUserId();
        log.debug("Getting daily limit for: {}", currentUserId);
        return userRepository.findDailyLimitByUserId(currentUserId).orElse(null);
    }

    @Transactional
    public UserResponse update(UserRequest request) {
        Jwt jwt = getCurrentJwt();
        UUID userId = parseUserId(jwt);
        userProvisioningService.ensureProvisioned(userId);
        log.debug("Updating user information for: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new DeletedUserTokenReceivedException("Unauthorized"));
        UserMapper.INSTANCE.updateEntity(request, user);
        return UserMapper.INSTANCE.toModel(
                userRepository.save(user),
                jwt.getClaimAsString(PREFERRED_USERNAME_CLAIM),
                jwt.getClaimAsString(EMAIL_CLAIM)
        );
    }

    public void delete() {
        UUID userId = getCurrentUserId();
        log.debug("Deleting user for: {}", userId);
        keycloakAdminClient.deleteUser(userId);
        tokenDenylistService.revokeToken(userId);
        userProvisioningService.evict(userId);
        deleteUserAssociationsService.deleteUserAndAssociations(userId);
    }

    public UUID getCurrentUserId() {
        log.debug("Getting current user's id");
        return parseUserId(getCurrentJwt());
    }

    public User getCurrentUserReference() {
        log.debug("Getting current user reference");
        UUID userId = getCurrentUserId();
        userProvisioningService.ensureProvisioned(userId);
        return userRepository.getReferenceById(userId);
    }

    private Jwt getCurrentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth && authentication.isAuthenticated()) {
            return jwtAuth.getToken();
        }
        throw new InvalidJwtTokenReceivedException("No valid JWT authentication found");
    }

    private UUID parseUserId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidJwtTokenReceivedException("Invalid subject claim in JWT", e);
        }
    }

}
