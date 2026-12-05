package com.keldorn.phenylalaninecalculatorapi.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.keldorn.phenylalaninecalculatorapi.dto.user.UserRequest;
import com.keldorn.phenylalaninecalculatorapi.exception.DeletedUserTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.exception.InvalidJwtTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;
import com.keldorn.phenylalaninecalculatorapi.repository.UserRepository;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenDenylistService tokenDenylistService;

    @Mock
    private KeycloakAdminClient keycloakAdminClient;

    @Mock
    private UserProvisioningService userProvisioningService;

    @Mock
    private DeleteUserAssociationsService deleteUserAssociationsService;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        setJwtAuthentication(
                TestEntityFactory.DEFAULT_USER_ID.toString(),
                TestEntityFactory.DEFAULT_USERNAME,
                TestEntityFactory.DEFAULT_EMAIL
        );
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getProfile_shouldThrowDeletedUserTokenReceivedException_whenMissingAfterProvisioning() {
        when(userRepository.findById(TestEntityFactory.DEFAULT_USER_ID)).thenReturn(Optional.empty());
        Assertions.assertThatThrownBy(() -> userService.getProfile())
                .isInstanceOf(DeletedUserTokenReceivedException.class);
    }

    @Test
    void getProfile_shouldThrowInvalidJwtTokenReceivedException_whenAuthenticationMissing() {
        SecurityContextHolder.clearContext();
        Assertions.assertThatThrownBy(() -> userService.getProfile())
                .isInstanceOf(InvalidJwtTokenReceivedException.class);
    }

    @Test
    void getProfile_shouldThrowInvalidJwtTokenReceivedException_whenSubjectIsNotUuid() {
        setJwtAuthentication("not-a-uuid", TestEntityFactory.DEFAULT_USERNAME, TestEntityFactory.DEFAULT_EMAIL);
        Assertions.assertThatThrownBy(() -> userService.getProfile())
                .isInstanceOf(InvalidJwtTokenReceivedException.class);
    }

    @Test
    void update_shouldThrowDeletedUserTokenReceivedException() {
        when(userRepository.findById(TestEntityFactory.DEFAULT_USER_ID)).thenReturn(Optional.empty());
        UserRequest userRequest = new UserRequest(null);
        Assertions.assertThatThrownBy(() -> userService.update(userRequest))
                .isInstanceOf(DeletedUserTokenReceivedException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void update_shouldThrowInvalidJwtTokenReceivedException_whenAuthenticationMissing() {
        SecurityContextHolder.clearContext();
        UserRequest userRequest = new UserRequest(null);
        Assertions.assertThatThrownBy(() -> userService.update(userRequest))
                .isInstanceOf(InvalidJwtTokenReceivedException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void delete_shouldDeleteFromKeycloakThenRevokeAndCleanUpLocalData() {
        UUID userId = TestEntityFactory.DEFAULT_USER_ID;
        userService.delete();
        InOrder order = inOrder(keycloakAdminClient, tokenDenylistService, userProvisioningService,
                deleteUserAssociationsService);
        order.verify(keycloakAdminClient).deleteUser(userId);
        order.verify(tokenDenylistService).revokeToken(userId);
        order.verify(userProvisioningService).evict(userId);
        order.verify(deleteUserAssociationsService).deleteUserAndAssociations(userId);
    }

    @Test
    void delete_shouldThrowInvalidJwtTokenReceivedException_whenAuthenticationMissing() {
        SecurityContextHolder.clearContext();
        Assertions.assertThatThrownBy(() -> userService.delete())
                .isInstanceOf(InvalidJwtTokenReceivedException.class);
        verify(keycloakAdminClient, never()).deleteUser(any());
        verify(tokenDenylistService, never()).revokeToken(any());
        verify(deleteUserAssociationsService, never()).deleteUserAndAssociations(any());
    }

    private void setJwtAuthentication(String subject, String username, String email) {
        Jwt jwt = Jwt.withTokenValue("mock-token")
                .header("alg", "RS256")
                .subject(subject)
                .claim("preferred_username", username)
                .claim("email", email)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, Collections.emptyList(), subject);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

}
