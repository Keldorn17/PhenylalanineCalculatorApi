package com.keldorn.phenylalaninecalculatorapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.keldorn.phenylalaninecalculatorapi.config.KeycloakProperties;
import com.keldorn.phenylalaninecalculatorapi.exception.KeycloakAdminException;

import java.util.UUID;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
public class KeycloakAdminClient {

    private final RestClient restClient;
    private final KeycloakProperties keycloakProperties;

    public KeycloakAdminClient(RestClient.Builder restClientBuilder, KeycloakProperties keycloakProperties) {
        this.keycloakProperties = keycloakProperties;
        this.restClient = restClientBuilder
                .baseUrl(keycloakProperties.getServerUrl())
                .build();
    }

    public void deleteUser(UUID userId) {
        log.debug("Deleting user {} from Keycloak realm {}", userId, keycloakProperties.getRealm());
        String adminAccessToken = fetchAdminAccessToken();
        try {
            restClient.delete()
                    .uri("/admin/realms/{realm}/users/{userId}", keycloakProperties.getRealm(), userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminAccessToken)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Deleted user {} from Keycloak realm {}", userId, keycloakProperties.getRealm());
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.warn("User {} was already absent in Keycloak realm {}", userId, keycloakProperties.getRealm());
                return;
            }
            throw new KeycloakAdminException("Failed to delete user from Keycloak: " + e.getStatusCode(), e);
        } catch (RestClientException e) {
            throw new KeycloakAdminException("Failed to communicate with Keycloak Admin API", e);
        }
    }

    private String fetchAdminAccessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", keycloakProperties.getAdminClientId());
        form.add("client_secret", keycloakProperties.getAdminClientSecret());

        try {
            TokenResponse response = restClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", keycloakProperties.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenResponse.class);
            if (response == null || response.accessToken() == null || response.accessToken().isBlank()) {
                throw new KeycloakAdminException("Empty access token returned by Keycloak");
            }
            return response.accessToken();
        } catch (RestClientException e) {
            throw new KeycloakAdminException("Failed to obtain Keycloak admin access token", e);
        }
    }

    private record TokenResponse(@JsonProperty("access_token") String accessToken) {}

}
