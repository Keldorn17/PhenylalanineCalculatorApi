package com.keldorn.phenylalaninecalculatorapi.filter;

import com.keldorn.phenylalaninecalculatorapi.exception.DeletedUserTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.exception.InvalidJwtTokenReceivedException;
import com.keldorn.phenylalaninecalculatorapi.service.TokenDenylistService;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

public class TokenDenylistFilter extends OncePerRequestFilter {

    private final TokenDenylistService tokenDenylistService;
    private final HandlerExceptionResolver resolver;

    public TokenDenylistFilter(TokenDenylistService tokenDenylistService,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.tokenDenylistService = tokenDenylistService;
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            UUID userId;
            try {
                userId = UUID.fromString(jwtAuth.getToken().getSubject());
            } catch (IllegalArgumentException | NullPointerException e) {
                SecurityContextHolder.clearContext();
                resolver.resolveException(request, response, null,
                        new InvalidJwtTokenReceivedException("Invalid subject claim in JWT", e));
                return;
            }
            if (tokenDenylistService.isRevoked(userId)) {
                SecurityContextHolder.clearContext();
                resolver.resolveException(request, response, null,
                        new DeletedUserTokenReceivedException("Account has been deleted"));
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

}
